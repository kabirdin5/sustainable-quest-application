from flask import Flask, jsonify, request
from pymongo import MongoClient
from werkzeug.security import generate_password_hash, check_password_hash
from gemini_utils import *
from flask_pydantic import validate
from models import UserModel, TrashTypeModel, SubmissionModel
from datetime import datetime, timezone
import uuid
import os
from datetime import datetime

app = Flask(__name__)

# Connect to MongoDB (Mongo container name in docker-compose)
client = MongoClient("mongodb://trash_rush_db:27017/")
db = client.trash_rush_database

# Collections
users = db.users
trashtypes = db.trashtypes
submissions = db.submissions

@app.route('/')
def home():
    return jsonify({"message": "Welcome to Trash Rush Backend!"})


@app.route('/tasks/generate', methods=['GET'])
def task_generate():
    """
    Generates a response using the Gemini API based on a prompt.

    This endpoint utilizes the Gemini API to analyze the prompt and generate
    a reply.

    Returns:
        Response: A JSON response containing either:
            - 'Gemini Response' with the model's generated text, or
            - 'error' with error details if an exception occurs.

    Raises:
        500 Internal Server Error: If the Gemini API key is missing or an
        unexpected error occurs during processing.
    """

    try:
        prompt = """
                Generate one litter-picking task for my app. 
                Don't include location (park bench, 50mtr radius)
                Use the following format:
                Task: <short task description>
                Difficulty: <Easy / Medium / Hard>
                Points: <integer>

                Examples:
                Task: Pick up 5 pieces of litter
                Difficulty: Easy
                Points: 10

                Task: Recycle 10 cans
                Difficulty: Medium
                Points: 25

                Task: Clean a litter hotspot completely
                Difficulty: Hard
                Points: 50

                Only output one new task each time.
                """

        prompt2 = "look at task and determine number of points for task (1-10), just output number only"


        assigned_task = AIOutput(prompt)

        points = AIOutput(f"{prompt2} {assigned_task}")


        return jsonify({
            "Gemini Response": f"{assigned_task}, {points.strip()}, {taskCompletionResponse} "})
    except Exception as e:
        return jsonify({"error": "Unexpected error", "details": str(e)}), 500


@app.route('/tasks/validate', methods=['GET','POST'])
def task_validate():
    '''
    Validates whether a video shows completion of a specific assigned task.

    This endpoint expects a JSON payload containing:
        - 'video_path': Path to the video file to be validated.
        - 'task': Description of the assigned task to check for.

    The function uses the validate_video_task() function to extract key frames
    from the video, send them to the Gemini AI model along with the task prompt,
    and returns whether the task was completed.

    Request Body (JSON):
        {
            "video_path": "<path_to_video>",
            "task": "<task_description>"
        }

    Returns:
        JSON response:
            - 200 OK: {"validation_result": "Task Completed" or "Task Not Completed"}
            - 400 Bad Request: {"error": "Missing video_path or task"}
            - 500 Internal Server Error: {"error": "Unexpected error", "details": "<error details>"}

    '''
    # We can pass in the path of the db-stored inputted video
    video_path = "backend/picking up litter on the beach.mp4"
    # taskCompletionResponse = validate_video_task(video_path, assigned_task)
    try:
        data = request.get_json()
        video_path = data.get("video_path")
        task = data.get("task")

        if not video_path or not task:
            return jsonify({"error": "Missing video_path or task"}), 400

        result = validate_video_task(video_path, task)
        return jsonify({"validation_result": result})
    except Exception as e:
        return jsonify({"error": "Unexpected error", "details": str(e)}), 500

@app.route('/validate', methods=['GET','POST'])
def task_validate_video_only():
    """
    Validates whether a video shows completion of any task (litter disposal), without specifying a task prompt.

    Stores result in DB with metadata

    This endpoint expects a JSON payload containing:
        - 'video_path': Path to the video file to be validated.

    This route is intended to support frontend validation logic.
    The frontend currently assumes that videos are already stored
    and only passes the video path (e.g., from the mobile upload directory).
    Frontend sends video, user_id, and video metadata as form-data

    The validate_video_task() function is called without a specific task prompt,
    which may result in less accurate or generic validation.

    Request Body (JSON):
        {
            "video_path": "<path_to_video>"
        }

    Returns:
        JSON response:
            - 200 OK: {"validation_result": "Task Completed" or "Task Not Completed"}
            - 400 Bad Request: {"error": "Missing video_path"}
            - 500 Internal Server Error: {"error": "Unexpected error", "details": "<error details>"}
    """
    # We can pass in the path of the db-stored inputted video
    try:
        video = request.files.get('video')
        user_id = request.form.get('user_id')
        task = request.form.get('task')  # Optional
        video_length = float(request.form.get('video_length', 0))
        video_format = request.form.get('video_format', 'mp4')
        video_timestamp = request.form.get('video_timestamp', datetime.now().isoformat())
        latitude = float(request.form.get('latitude'))
        longitude = float(request.form.get('longitude'))

        if not video or not user_id:
            return jsonify({"error": "Missing video or user_id"}), 400

        # Save uploaded video
        upload_folder = "uploaded_videos"
        os.makedirs(upload_folder, exist_ok=True)
        video_filename = f"{uuid.uuid4()}.{video_format}"
        video_path = os.path.join(upload_folder, video_filename)
        video.save(video_path)

        # Run validation
        result = validate_video_task(video_path, task)

        # Prepare SubmissionModel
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
            submissionStatus="approved" if "task completed" in result.lower() else "rejected",
            submissionTimestamp=datetime.utcnow(),
            validationTimestamp=datetime.utcnow(),
            pointsAwarded=10 if "task completed" in result.lower() else 0  # Arbitrary for now
        )

        # Insert into DB
        submissions.insert_one(submission.model_dump())

        # Update user points
        if "task completed" in result.lower():
            users.update_one(
                {"_id": user_id},
                {
                    "$inc": {"points": submission.pointsAwarded, "totalCompletedTasks": 1}
                }
            )

        # Clean up
        os.remove(video_path)

        return jsonify({"validation_result": result}), 200

    except Exception as e:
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
        if users.find_one({"email": body.email}):
            return jsonify({"error": "Email already registered"}), 400
        if users.find_one({"username": body.username}):
            return jsonify({"error": "Username is taken"}), 400

        # Hash password before storing
        hashed_password = generate_password_hash(body.password)

        user_dict = body.model_dump()
        user_dict["password"] = hashed_password
        user_dict["registrationDate"] = datetime.now(timezone.utc)

        users.insert_one(user_dict)

        return jsonify({"message": "User created successfully"}), 201
    except Exception as e:
        return jsonify({"error": "Unexpected error", "details": str(e)}), 500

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
        data = request.get_json()
        submittedUsernameEmail = data.get("usernameEmail")
        submittedPassword = data.get("password")

        if not submittedUsernameEmail or not submittedPassword:
            return jsonify({"error": "Username/Email and password are required"}), 400

        # Allow login with either email or username
        user = users.find_one({
            "$or": [
                {"email": submittedUsernameEmail},
                {"username": submittedUsernameEmail}
            ]
        })

        if not user:
            return jsonify({"error": "Invalid credentials"}), 401

        if not check_password_hash(user["password"], submittedPassword):
            return jsonify({"error": "Invalid credentials"}), 401

        return jsonify({
            "message": "Login successful",
            "user_id": str(user["_id"]),
            "username": user["username"]
        }), 200
    except Exception as e:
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
    trashtypes.insert_one(body.model_dump())
    return jsonify({"message": "Trash type added successfully"}), 201


@app.route('/leaderboard', methods=['GET'])
def get_leaderboard():
    """
    Returns a leaderboard of top 20 users sorted by points in descending order.
    """
    try:
        top20leaderboard = list(users.find({}, {"_id": 0, "username": 1, "points": 1}).sort("points", -1).limit(20))
        return jsonify(top20leaderboard)
    except Exception as e:
        return jsonify({"error": "Unable to fetch leaderboard", "details": str(e)}), 500


@app.route('/heatmap', methods=['GET'])
def get_heatmap_data():
    """
    Returns location-based heatmap data based on approved submissions.
    """
    try:
        approved_submissions = submissions.find(
            {"submissionStatus": "approved"},
            {
                "_id": 0,
                "videoMetaData.location": 1,
                "pointsAwarded": 1,
                "validationTimestamp": 1
            }
        )

        heatmap_data = []
        for submission in approved_submissions:
            location = submission.get("videoMetaData", {}).get("location")
            points = submission.get("pointsAwarded", 0)
            validation_time = submission.get("validationTimestamp")
            if location and validation_time:
                heatmap_data.append({
                    "location": location,
                    "strength": points,
                    "validationTime": validation_time
                })

        return jsonify(heatmap_data)
    except Exception as e:
        return jsonify({"error": "Unable to fetch heatmap data", "details": str(e)}), 500


if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)
