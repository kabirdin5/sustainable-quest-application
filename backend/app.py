from flask import Flask, jsonify
from pymongo import MongoClient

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

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)
