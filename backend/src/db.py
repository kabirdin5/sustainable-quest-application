from pymongo import MongoClient
from bson import ObjectId
from datetime import datetime, timezone, timedelta
import os

# MongoDB connection
MONGO_URI = os.getenv("MONGO_URI", "mongodb://trash_rush_db:27017/")
client = MongoClient(MONGO_URI)
db = client.trash_rush_database

# Collections
users = db.users
trashtypes = db.trashtypes
submissions = db.submissions

def get_db():
    return db

# Users collection operations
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

def insert_user(user_data):
    return users.insert_one(user_data)

def get_top_users(limit=20):
    return list(users.find({}, {"_id": 0, "username": 1, "points": 1}).sort("points", -1).limit(limit))

# Trash Types collection operations
def insert_trash_type(trash_type_data):
    return trashtypes.insert_one(trash_type_data)

def find_trash_type_by_name(trash_type_name):
    return trashtypes.find_one({"trashType": trash_type_name}, {"_id": 0})

def get_trash_types():
    return list(trashtypes.find({}, {"_id": 0}))


# Submissions collection operations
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

# Heatmap retrieval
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

# Submission insertion
def insert_submission(submission_data):
    return submissions.insert_one(submission_data)

# Update User's score on submission
def update_user_points_on_submission(user_id, points_awarded):
    return users.update_one(
        {"_id": user_id},
        {
            "$inc": {
                "points": points_awarded,
                "totalCompletedTasks": 1
            }
        }
    )

def get_user_by_id(user_id):
    return users.find_one({"_id": ObjectId(user_id)})