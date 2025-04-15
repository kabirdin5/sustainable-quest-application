from flask import Flask, jsonify, request
from pymongo import MongoClient
import os
import requests
from gemini_utils import *

app = Flask(__name__)

# Connect to MongoDB (Mongo container name in docker-compose)
client = MongoClient("mongodb://trash_rush_db:27017/")
db = client.trash_rush_database
collection = db.test_collection

@app.route('/')
def home():
    return jsonify({"message": "Welcome to Trash Rush Backend!"})

@app.route('/add', methods=['POST'])
def add_data():
    """Insert a sample document into MongoDB"""
    sample_data = {"name": "Trash Item", "category": "Plastic"}
    collection.insert_one(sample_data)
    return jsonify({"message": "Data added!"})

@app.route('/get', methods=['GET'])
def get_data():
    """Fetch all documents from MongoDB"""
    data = list(collection.find({}, {"_id": 0}))
    return jsonify(data)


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
        video_path = "backend/picking up litter on the beach.mp4"
        taskCompletionResponse = validate_video_task(video_path, assigned_task)

        return jsonify({"Gemini Response": f"{assigned_task}, {points.strip()}, {taskCompletionResponse} "})
    except Exception as e:
        return jsonify({"error": "Unexpected error", "details": str(e)}), 500


@app.route('/tasks/validate', methods=['GET','POST'])
def task_validate():
    # We can pass in the path of the db-stored inputted video
    video_path = "backend/picking up litter on the beach.mp4"
    # taskCompletionResponse = validate_video_task(video_path, assigned_task)


@app.route('/validate', methods=['GET','POST'])
def task_validate():
    '''


    '''
    # We can pass in the path of the db-stored inputted video
    video_path = "backend/picking up litter on the beach.mp4"
    taskCompletionResponse = validate_video_task(video_path)

    return jsonify({"Status: " : f"{taskCompletionResponse}"})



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

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)
