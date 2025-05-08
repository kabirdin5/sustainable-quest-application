from pymongo import MongoClient
from bson import ObjectId
from datetime import datetime, timezone, timedelta
import os
from models import LogModel

# MongoDB connection
MONGO_URI = os.getenv("MONGO_URI", "mongodb://trash_rush_db:27017/")
client = MongoClient(MONGO_URI)
db = client.trash_rush_database

# Collections
users = db.users
trashtypes = db.trashtypes
submissions = db.submissions
logs = db.logs

def get_db():
    return db

# Users collection operations

# User insertion
def insert_user(user_data):
    return users.insert_one(user_data)

# Retrieve specific user information
def get_user_by_id(user_id):
    return users.find_one({"_id": ObjectId(user_id)})

# Retrieve top users based on points
def get_top_users(limit=20):
    return list(users.find({}, {"_id": 0, "username": 1, "points": 1}).sort("points", -1).limit(limit))

def find_user_by_email(email):
    return users.find_one({"email": email})

def find_user_by_username(username):
    return users.find_one({"username": username})

def find_user_by_username_or_email(username_email):
    return users.find_one({
        "$or": [
            {"email": username_email},
            {"username": username_email}
        ]
    })

# Update User's score on submission
def update_user_points_on_submission(user_id, points_awarded):
    return users.update_one(
        {"_id": ObjectId(user_id)},
        {
            "$inc": {
                "points": points_awarded,
                "totalCompletedTasks": 1
            }
        }
    )


# Trash Types collection operations

# Trash type insertion
def insert_trash_type(trash_type_data):
    return trashtypes.insert_one(trash_type_data)

def find_trash_type_by_name(trash_type_name):
    return trashtypes.find_one({"trashType": trash_type_name}, {"_id": 0})

def get_trash_types():
    return list(trashtypes.find({}, {"_id": 0}))

# Submissions collection operations

# Submission insertion
def insert_submission(submission_data):
    return submissions.insert_one(submission_data)

# Retrieve submissions marked as approved
def get_approved_submissions():
    return submissions.find(
        {"submissionStatus": "approved"},
        {
            "_id": 0,
            "videoMetaData.location": 1,
            "pointsAwarded": 1,
            "validationTimestamp": 1
        }
    )

# Retrieves information required for heatmap display
def get_heatmap():
    approved_submissions = get_approved_submissions()
    heatmap_data = []
    now = datetime.now(timezone.utc)
    cutoff = now - timedelta(days=14)

    for submission in approved_submissions:
        location = submission.get("videoMetaData", {}).get("location")
        points = submission.get("pointsAwarded", 0)
        validation_time = submission.get("validationTimestamp")

        if location and validation_time and validation_time >= cutoff:
            heatmap_data.append({
                "location": location,
                "strength": points,
                "validationTime": validation_time
            })
    return heatmap_data


# Logs collection operations

# Log insertion
def insert_log(event_type, message, metadata=None):
    log_data = {
        "eventType": event_type,
        "message": message,
        "metadata": metadata or {},
        "timestamp": datetime.now(timezone.utc)
    }
    log_model = LogModel(**log_data)
    return logs.insert_one(log_model.model_dump())

# Retrieve logs
def get_logs(event_type=None, limit=40):
    query = {}
    if event_type:
        query["eventType"] = {"$regex": f"^{event_type}"}
    return list(logs.find(query).sort("timestamp", -1).limit(limit))
