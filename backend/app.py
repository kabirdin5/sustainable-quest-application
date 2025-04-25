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
    get_approved_submissions,
    get_heatmap
)

app = Flask(__name__)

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
            "Gemini Response": f"{assigned_task}, {points.strip()}"
        })
    except Exception as e:
        return jsonify({"error": "Unexpected error", "details": str(e)}), 500

@app.route('/tasks/validate', methods=['POST'])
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

    This endpoint expects a JSON payload containing:
        - 'video_path': Path to the video file to be validated.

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
    try:
        data = request.get_json()
        video_path = data.get("video_path")

        if not video_path:
            return jsonify({"error": "Missing video_path"}), 400

        result = validate_video_task(video_path)
        return jsonify({"validation_result": result})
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
        if find_user_by_email(body.email):
            return jsonify({"error": "Email already registered"}), 400
        if find_user_by_username(body.username):
            return jsonify({"error": "Username is taken"}), 400

        hashed_password = generate_password_hash(body.password)
        user_dict = body.model_dump()
        user_dict["password"] = hashed_password
        user_dict["registrationDate"] = datetime.now(timezone.utc)

        insert_user(user_dict)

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

        user = find_user_by_username_or_email(submittedUsernameEmail)

        if not user or not check_password_hash(user["password"], submittedPassword):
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
    try:
        insert_trash_type(body.model_dump())
        return jsonify({"message": "Trash type added successfully"}), 201
    except Exception as e:
        return jsonify({"error": "Unexpected error", "details": str(e)}), 500


@app.route('/leaderboard', methods=['GET'])
def get_leaderboard():
    """
    Returns a leaderboard of top 20 users sorted by points in descending order.
    """
    try:
        top20leaderboard = get_top_users(limit=20)
        return jsonify(top20leaderboard)
    except Exception as e:
        return jsonify({"error": "Unable to fetch leaderboard", "details": str(e)}), 500


@app.route('/heatmap', methods=['GET'])
def get_heatmap_data():
    """
    Returns location-based heatmap data based on approved submissions.
    """
    try:
        heatmap_data = get_heatmap()
        return jsonify(heatmap_data)
    except Exception as e:
        return jsonify({"error": "Unable to fetch heatmap data", "details": str(e)}), 500


if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)
