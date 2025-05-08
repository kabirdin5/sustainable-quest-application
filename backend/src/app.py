"""
Flask API routes for Trash Rush backend.
Includes user registration, login, submissions, trash type management, leaderboard, heatmap, and logs.
"""

from flask import Flask, jsonify, request
from werkzeug.security import generate_password_hash, check_password_hash
from gemini_utils import *
from flask_pydantic import validate
from models import UserModel, TrashTypeModel, SubmissionModel
from datetime import datetime, timezone
from db import (
    find_user_by_email,
    find_user_by_username,
    find_user_by_username_or_email,
    insert_user,
    insert_trash_type,
    get_top_users,
    get_user_by_id,
    get_heatmap,
    insert_submission,
    update_user_points_on_submission,
    trashtypes,
    insert_log, get_logs,
    find_trash_type_by_name,
    get_trash_types
)
import uuid
import os
from trash_match import *

app = Flask(__name__)
app.config['MAX_CONTENT_LENGTH'] = 150 * 1024 * 1024 # 150 MB

@app.route('/')
def home():
    return jsonify({"message": "Welcome to Trash Rush Backend!"})

@app.route('/user/<user_id>', methods=['GET'])
def get_user_profile(user_id):
    """
    Retrieves user profile information by user_id.

    URL parameter:
        user_id: MongoDB ObjectId of the user

    Returns:
        JSON response with user profile info or error.
    """
    try:
        # Retrieve user document from the database by user ID
        user = get_user_by_id(user_id)

        # If the user does not exist, return a 404 error response
        if not user:
            return jsonify({"error": "User not found"}), 404

        # Convert MongoDB ObjectId to string for JSON serialization
        user["_id"] = str(user["_id"])

        # Return the user profile data as JSON
        return jsonify(user), 200

    except Exception as e:
        # Handle and return unexpected server errors
        return jsonify({"error": "Unexpected error", "details": str(e)}), 500

@app.route('/validate', methods=['GET','POST'])
def validate_video_only():
    """
    Validates whether a video shows completion of any litter disposal activity (without a specific assigned task).

    This endpoint is used by the frontend for general litter validation logic.
    It accepts a video file and metadata, validates the video using Gemini AI,
    stores the submission and updates user points accordingly.

    Expected Form-Data:
        - video: The uploaded video file.
        - user_id: ID of the user submitting the video.
        - video_length: (Optional) Length of the video in seconds.
        - video_format: (Optional) Format of the video (e.g., 'mp4').
        - video_timestamp: (Optional) ISO timestamp of when the video was taken.
        - latitude: Latitude coordinate of the video location.
        - longitude: Longitude coordinate of the video location.

    Returns:
        - 200 OK: {"validation_result": "Task Completed" or "Task Not Completed"}
        - 400 Bad Request: {"error": "Missing video or user_id"}
        - 500 Internal Server Error: {"error": "Unexpected error", "details": "<error details>"}
    """
    try:
        # Get uploaded video and form data
        video = request.files.get('video')
        user_id = request.form.get('user_id')
        video_length = float(request.form.get('video_length', 0))
        video_format = request.form.get('video_format', 'mp4')
        video_timestamp = request.form.get('video_timestamp', datetime.now().isoformat())
        latitude = float(request.form.get('latitude', 0))
        longitude = float(request.form.get('longitude', 0))

        # Check for required inputs
        if not video or not user_id:
            return jsonify({"error": "Missing video or user_id"}), 400

        # Save the uploaded video
        upload_folder = "uploaded_videos"
        os.makedirs(upload_folder, exist_ok=True)
        video_filename = f"{uuid.uuid4()}.{video_format}"
        video_path = os.path.join(upload_folder, video_filename)
        video.save(video_path)

        # Run AI-based validation and trash type detection
        result = validate_video_task(video_path)
        trash_type_detected = detect_dominant_trash_type(video_path)

        # Get existing trash types from database
        existing_trash_docs = list(trashtypes.find({}, {"trashType": 1, "pointReward": 1}))
        existing_trash_types = [doc["trashType"] for doc in existing_trash_docs]

        # Try to match detected trash type to known types
        matched_trash_type = fuzzy_match_trash_type(trash_type_detected, existing_trash_types)

        # Determine point score
        if matched_trash_type:
            score = next(doc["pointReward"] for doc in existing_trash_docs if doc["trashType"] == matched_trash_type)
        else:
            score = assign_points_for_trash_type(trash_type_detected)

            existing = trashtypes.find_one({"trashType": trash_type_detected})
            if not existing:
                trashtypes.insert_one({"trashType": trash_type_detected, "pointReward": score})
            else:
                score = existing["pointReward"]

        # Check if disposal was successful
        wasDisposed = "task completed" in result.lower()

        # Create submission object
        submission = SubmissionModel(
            user_id=user_id,
            videoMetaData={
                "videoLength": video_length,
                "videoFormat": video_format,
                "location": {
                    "type": "Point",
                    "coordinates": [longitude, latitude]
                },
                "videoTimestamp": datetime.fromisoformat(video_timestamp)
            },
            submissionStatus="approved" if wasDisposed else "rejected",
            submissionTimestamp=datetime.now(timezone.utc),
            validationTimestamp=datetime.now(timezone.utc),
            pointsAwarded=score if wasDisposed else 0
        )

        # Insert submission into DB
        insert_submission(submission.model_dump())

        # Log the submission outcome
        insert_log(
            event_type="video_submission_outcome",
            message=(
                f"Submission by user {user_id} was {submission.submissionStatus}."
            ),
            metadata={
                "pointsAwarded": submission.pointsAwarded,
                "trashType": matched_trash_type or trash_type_detected,
                "validationResult": result
            }
        )

        # Update user points if successful
        if wasDisposed:
            update_user_points_on_submission(user_id, submission.pointsAwarded)

        # Clean up by deleting temporary video path
        os.remove(video_path)

        return jsonify({
            "validation_result": result,
            "trash_type": matched_trash_type or trash_type_detected,
            "points_awarded": score if wasDisposed else 0
        }), 200

    except Exception as e:

        insert_log(
            event_type="video_submission_failed",
            message=f"Submission failed for user {request.form.get('user_id')}.",
            metadata={"error": str(e)}
        )

        # Handle and return unexpected server errors
        return jsonify({"error": "Unexpected error", "details": str(e)}), 500



'''
@app.route('/upload', methods=['POST'])
def upload_video():
    video = request.files['video']
    assigned_task = request.form.get('assigned_task')

    if not video or not assigned_task:
        return jsonify({'error': 'Missing video or task'}), 400

    UPLOAD_FOLDER = 0 # change this
    filepath = os.path.join(UPLOAD_FOLDER, video.filename)
    video.save(filepath)

    result = validate_video_task(filepath, assigned_task)

    return jsonify({'validation_result': result})
'''

@app.route('/trashtypes', methods=['GET'])
def get_all_trash_types():
    """
    Retrieves all available trash types stored in the database.

    This endpoint is primarily used for inspection, debugging, and validation purposes.
    It queries the `trashtypes` MongoDB collection and returns all entries without their internal `_id` field.

    Returns:
        JSON: A list of trash type objects, each containing:
            - trashType (str): The standardized label of the trash item.
            - pointReward (int): The reward points assigned to that trash type.

        Example:
        [
            {
                "trashType": "Plastic bottle",
                "pointReward": 5
            },
            ...
        ]

        On failure:
        {
            "error": "Failed to fetch trash types",
            "details": "<error message>"
        }

    Raises:
        500 Internal Server Error: If a database retrieval error occurs.
    """
    try:
        # Fetch all trash types from the database
        all_types = get_trash_types()

        # Return the list of trash types as JSON
        return jsonify(all_types), 200

    except Exception as e:
        # Handle unexpected server errors
        return jsonify({"error": "Failed to fetch trash types", "details": str(e)}), 500


@app.route('/register', methods=['POST'])
@validate()
def registration(body: UserModel):
    """
    Registers a new user account and stores it in the database.

    Request Body (JSON):
        {
            "username": "<username>",
            "email": "<email>",
            "password": "<plaintextPassword>"
        }

    Returns:
        JSON response:
            - 201 Created: {"message": "User created successfully"}
            - 400 Bad Request: {"error": "Email already registered" or "Username is taken"}
            - 500 Internal Server Error: {"error": "Unexpected error"}
    """
    try:
        # Check if email is already used
        if find_user_by_email(body.email):
            return jsonify({"error": "Email already registered."}), 400
        if find_user_by_username(body.username):
            return jsonify({"error": "Username is taken."}), 400

        # Hash password before storing
        hashed_password = generate_password_hash(body.password)

        # Prepare user record for insertion
        user_dict = body.model_dump()
        user_dict["password"] = hashed_password
        user_dict["registrationDate"] = datetime.now(timezone.utc)
        insert_user(user_dict)

        # Log successful registration
        insert_log(
            event_type="user_registration_success",
            message=f"User '{body.username}' registered successfully.",
            metadata={"email": body.email}
        )

        return jsonify({"message": "User created successfully."}), 201

    except Exception as e:
        # Log registration failure
        insert_log(
            event_type="user_registration_failed",
            message=f"Registration failed for email '{body.email}'.",
            metadata={"error": str(e)}
        )

        # Handle unexpected server errors
        return jsonify({"error": "Unexpected error.", "details": str(e)}), 500
      

@app.route('/login', methods=['POST'])
def login():
    """
    Logs in a user using email or username and password.

    Request Body (JSON):
        {
            "usernameEmail": "<username or email>",
            "password": "<plaintextPassword>"
        }

    Returns:
        JSON response:
            - 200 OK: {"message": "Login successful", "user_id": "<user_id>"}
            - 401 Unauthorized: {"error": "Invalid credentials"}
    """
    try:
        # Parse incoming JSON data
        data = request.get_json()
        submittedUsernameEmail = data.get("usernameEmail")
        submittedPassword = data.get("password")

        # Check if both username/email and password were provided
        if not submittedUsernameEmail or not submittedPassword:
            return jsonify({"error": "All fields are required."}), 400

        # Find the user in the database by username or email
        user = find_user_by_username_or_email(submittedUsernameEmail)

        # Check if user exists and password matches (using hashed check)
        if not user or not check_password_hash(user["password"], submittedPassword):
            return jsonify({"error": "Invalid credentials"}), 401

        # Return success response with user ID and username
        return jsonify({
            "message": "Login successful",
            "user_id": str(user["_id"]),
            "username": user["username"]
        }), 200

    except Exception as e:
        # Handle unexpected server errors
        return jsonify({"error": "Unexpected error", "details": str(e)}), 500


@app.route('/trashtypes', methods=['POST'])
@validate()
def create_trash_type(body: TrashTypeModel):
    """
    Creates a new trash type and stores it in the database.

    This endpoint allows an admin or system function to define a new type of trash
    that can be recognized and rewarded by the app.

    Request Body (JSON):
        {
            "trashType": "<string>",
            "pointReward": <integer>
        }

    Returns:
        JSON response:
            - 201 Created: {"message": "Trash type added successfully"}
            - 500 Internal Server Error: {"error": "Unexpected error"}
    """
    try:
        # Check if the trash type already exists in the database
        existing = find_trash_type_by_name(body.trashType)
        if existing:
            # If it exists, return conflict error
            return jsonify({"error": "Trash type already exists"}), 409

        # Insert the new trash type into the database
        insert_trash_type(body.model_dump())

        # Return success message
        return jsonify({"message": "Trash type added successfully"}), 201

    except Exception as e:
        # Handle unexpected server errors
        return jsonify({"error": "Unexpected error", "details": str(e)}), 500


@app.route('/leaderboard', methods=['GET'])
def get_leaderboard():
    """
    Returns a leaderboard of top 20 users sorted by points in descending order.
    """
    try:
        # Fetch the top 20 users from the database, sorted by points
        top20leaderboard = get_top_users(limit=20)

        # Return the leaderboard data as JSON
        return jsonify(top20leaderboard)

    except Exception as e:
        # Handle and return unexpected server errors
        return jsonify({"error": "Unable to fetch leaderboard", "details": str(e)}), 500


@app.route('/heatmap', methods=['GET'])
def get_heatmap_data():
    """
    Returns location-based heatmap data from approved submissions.

    Each item includes:
        - location (GeoJSONPoint): Geographic coordinates.
        - strength (int): Points awarded.
        - validationTime (datetime): Timestamp when validated.

    Returns:
        JSON list of heatmap entries.
    """

    try:
        # Retrieve heatmap data from the database (last 14 days of approved submissions)
        heatmap_data = get_heatmap()

        # Return the heatmap data as a JSON response
        return jsonify(heatmap_data)

    except Exception as e:
        # Handle and return unexpected server errors
        return jsonify({"error": "Unable to fetch heatmap data", "details": str(e)}), 500


@app.route('/logs', methods=['GET'])
def fetch_logs():
    """
    Retrieves logs from the database.

    Optional query params:
    - event_type: Filter logs by event type (e.g., 'user_registration', 'video_submission_created')
    - limit: Max number of logs to retrieve (default 40, maximum 100)

    Returns:
        JSON list of logs.
    """
    try:
        # Get optional query parameters from the request
        event_type = request.args.get('event_type')
        limit = int(request.args.get('limit', 40))

        # Cap the limit to a maximum of 100 to prevent large responses
        limit = min(limit, 100)

        # Fetch logs from the database using the provided filters
        logs = get_logs(event_type=event_type, limit=limit)

        # Convert MongoDB ObjectIds to strings for JSON serialization
        for log in logs:
            log["_id"] = str(log["_id"])

        # Return the list of logs as JSON
        return jsonify(logs), 200

    except Exception as e:
        # Handle and return unexpected server errors
        return jsonify({"error": "Unable to fetch logs", "details": str(e)}), 500


# @app.route('/tasks/generate', methods=['GET'])
# def task_generate():
#     """
#     Generates a response using the Gemini API based on a prompt.

#     This endpoint utilizes the Gemini API to analyze the prompt and generate
#     a reply.

#     Returns:
#         Response: A JSON response containing either:
#             - 'Gemini Response' with the model's generated text, or
#             - 'error' with error details if an exception occurs.

#     Raises:
#         500 Internal Server Error: If the Gemini API key is missing or an
#         unexpected error occurs during processing.
#     """
#     try:
#         prompt = """
#                 Generate one litter-picking task for my app.
#                 Don't include location (park bench, 50mtr radius)
#                 Use the following format:
#                 Task: <short task description>
#                 Difficulty: <Easy / Medium / Hard>
#                 Points: <integer>

#                 Examples:
#                 Task: Pick up 5 pieces of litter
#                 Difficulty: Easy
#                 Points: 10

#                 Task: Recycle 10 cans
#                 Difficulty: Medium
#                 Points: 25

#                 Task: Clean a litter hotspot completely
#                 Difficulty: Hard
#                 Points: 50

#                 Only output one new task each time.
#                 """

#         prompt2 = "look at task and determine number of points for task (1-10), just output number only"

#         assigned_task = AIOutput(prompt)
#         points = AIOutput(f"{prompt2} {assigned_task}")

#         return jsonify({
#             "Gemini Response": f"{assigned_task}, {points.strip()}"
#         })
#     except Exception as e:
#         return jsonify({"error": "Unexpected error", "details": str(e)}), 500

# @app.route('/tasks/validate', methods=['POST'])
# def task_validate():
#     '''
#     Validates whether a video shows completion of a specific assigned task.

#     This endpoint expects a JSON payload containing:
#         - 'video_path': Path to the video file to be validated.
#         - 'task': Description of the assigned task to check for.

#     The function uses the validate_video_task() function to extract key frames
#     from the video, send them to the Gemini AI model along with the task prompt,
#     and returns whether the task was completed.

#     Request Body (JSON):
#         {
#             "video_path": "<path_to_video>",
#             "task": "<task_description>"
#         }

#     Returns:
#         JSON response:
#             - 200 OK: {"validation_result": "Task Completed" or "Task Not Completed"}
#             - 400 Bad Request: {"error": "Missing video_path or task"}
#             - 500 Internal Server Error: {"error": "Unexpected error", "details": "<error details>"}

#     '''
#     try:
#         data = request.get_json()
#         video_path = data.get("video_path")
#         task = data.get("task")

#         if not video_path or not task:
#             return jsonify({"error": "Missing video_path or task"}), 400

#         result = validate_video_task(video_path, task)
#         return jsonify({"validation_result": result})
#     except Exception as e:
#         return jsonify({"error": "Unexpected error", "details": str(e)}), 500

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)
