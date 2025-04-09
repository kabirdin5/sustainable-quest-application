from flask import Flask, jsonify
from pymongo import MongoClient
import os
import requests
from dotenv import load_dotenv

load_dotenv()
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

@app.route('/test-gemini', methods=['GET'])
def test_gemini():
    api_key = os.getenv('GEMINI_API_KEY')
    if not api_key:
        return jsonify({"error": "Gemini API key not found"}), 500

    url = f'https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent?key={api_key}'
    payload = {
        "contents": [
            {
                "parts": [
                    {"text": "Hello, who are you?"}
                ]
            }
        ]
    }

    try:
        response = requests.post(url, json=payload, headers={"Content-Type": "application/json"})
        response.raise_for_status()
        return jsonify(response.json())
    except requests.exceptions.RequestException as e:
        return jsonify({"error": str(e)}), 500


if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)
