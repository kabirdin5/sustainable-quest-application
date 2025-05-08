"""
Database helper functions for MongoDB collections: users, trashtypes, submissions, logs.
"""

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
    """
    Returns the MongoDB database instance.

    Returns:
        Database: The MongoDB database object.
    """

    return db

# Users collection operations

def insert_user(user_data):
    """
    Inserts a new user document into the 'users' collection.

    Args:
        user_data (dict): The user data to insert.

    Returns:
        InsertOneResult: The result of the insert operation.
    """

    return users.insert_one(user_data)

def get_user_by_id(user_id):
    """
    Retrieves a user document by its ObjectId.

    Args:
        user_id (str): The user’s ObjectId as a string.

    Returns:
        dict or None: The user document, or None if not found.
    """

    return users.find_one({"_id": ObjectId(user_id)})

def get_top_users(limit=20):
    """
    Retrieves the top users sorted by points in descending order.

    Args:
        limit (int): The maximum number of users to return.

    Returns:
        list: A list of user documents with 'username', 'points' and 'profilePic' fields.
    """

    return list(users.find({}, {"_id": 0, "username": 1, "points": 1, "profilePic": 1}).sort("points", -1).limit(limit))

def find_user_by_email(email):
    """
    Checks if a user with the given email already exists in the database.

    Args:
        email (str): The email address to check.

    Returns:
        dict or None: The user document if found, or None if not found.
    """

    return users.find_one({"email": email})

def find_user_by_username(username):
    """
    Checks if a user with the given username already exists in the database.

    Args:
        username (str): The username to check.

    Returns:
        dict or None: The user document if found, or None if not found.
    """

    return users.find_one({"username": username})

def find_user_by_username_or_email(username_email):
    """
    Finds an existing user by either username or email.

    Args:
        username_email (str): The username or email to search for.

    Returns:
        dict or None: The user document if found, or None if not found.
    """

    return users.find_one({
        "$or": [                            # matches if either condition is true
            {"email": username_email},
            {"username": username_email}
        ]
    })

def update_user_points_on_submission(user_id, points_awarded):
    """
    Updates a user's points and completed task count after a submission.

    Args:
        user_id (str): The user’s ObjectId as a string.
        points_awarded (int): Points to add to the user’s account.

    Returns:
        UpdateResult: The result of the update operation.
    """

    return users.update_one(
        {"_id": ObjectId(user_id)},
        {
            "$inc": {                       # increments the specified fields by the given values
                "points": points_awarded,
                "totalCompletedTasks": 1
            }
        }
    )

def update_user_profile_pic(user_id, profile_pic):
    """
    Update the profile picture for a specific user in the database.

    Args:
        user_id (str): The ID of the user (as a string).
        profile_pic (str): The filename of the new profile picture.

    Returns:
        pymongo.results.UpdateResult: Result object indicating the outcome of the update operation.
    """

    return users.update_one(
        {"_id": ObjectId(user_id)},
        {"$set": {"profilePic": profile_pic}}
    )

def update_user_map_style(user_id, map_style):
    """
    Update the map style preference for a specific user in the database.

    Args:
        user_id (str): The ID of the user (as a string).
        map_style (str): The name or identifier of the selected map style.

    Returns:
        pymongo.results.UpdateResult: Result object indicating the outcome of the update operation.
    """
    return users.update_one(
        {"_id": ObjectId(user_id)},
        {"$set": {"mapStyle": map_style}}
    )

def get_user_map_style(user_id):
    """
    Retrieve the saved map style for a specific user.

    Args:
        user_id (str): The ID of the user (as a string).

    Returns:
        str or None: The map style filename if found, otherwise None.
    """
    user = users.find_one({"_id": ObjectId(user_id)}, {"mapStyle": 1})
    return user.get("mapStyle") if user else None


# Trash Types collection operations

# Trash type insertion
def insert_trash_type(trash_type_data):
    """
    Inserts a new trash type document into the 'trashtypes' collection.

    Args:
        trash_type_data (dict): The trash type data to insert.

    Returns:
        InsertOneResult: The result of the insert operation.
    """

    return trashtypes.insert_one(trash_type_data)

def find_trash_type_by_name(trash_type_name):
    """
    Finds a trash type document by its name.

    Args:
        trash_type_name (str): The name of the trash type.

    Returns:
        dict or None: The trash type document, or None if not found.
    """

    return trashtypes.find_one({"trashType": trash_type_name}, {"_id": 0})

def get_trash_types():
    """
    Retrieves all trash type documents.

    Returns:
        list: A list of trash type documents without the '_id' field.
    """

    return list(trashtypes.find({}, {"_id": 0}))

# Submissions collection operations

def insert_submission(submission_data):
    """
    Inserts a new submission document into the 'submissions' collection.

    Args:
        submission_data (dict): The submission data to insert.

    Returns:
        InsertOneResult: The result of the insert operation.
    """

    return submissions.insert_one(submission_data)

def get_approved_submissions():
    """
    Retrieves submissions that are marked as approved.

    Returns:
        Cursor: A MongoDB cursor that can be iterated or converted to a list of documents
                with location, points, and validation timestamp.
    """

    return submissions.find(
        {"submissionStatus": "approved"},
        {
            "_id": 0,
            "videoMetaData.location": 1,
            "pointsAwarded": 1,
            "validationTimestamp": 1
        }
    )

def get_heatmap():
    """
    Retrieves location-based heatmap data from approved submissions
    within the last 14 days.

    Returns:
        list: A list of dictionaries containing location, strength (points),
              and validation time for each submission.
    """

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

def insert_log(event_type, message, metadata=None):
    """
    Inserts a log entry into the 'logs' collection.

    Args:
        event_type (str): Type of event (e.g., 'video_submission_outcome').
        message (str): Human-readable description of the event.
        metadata (dict, optional): Additional metadata for the log.

    Returns:
        InsertOneResult: The result of the insert operation.
    """

    log_data = {
        "eventType": event_type,
        "message": message,
        "metadata": metadata or {},
        "timestamp": datetime.now(timezone.utc)
    }
    log_model = LogModel(**log_data)        # validates log format using Pydantic model
    return logs.insert_one(log_model.model_dump())

def get_logs(event_type=None, limit=40):
    """
    Retrieves log entries, optionally filtered by event type.

    Args:
        event_type (str, optional): Event type prefix to filter logs.
        limit (int): Maximum number of logs to return.

    Returns:
        list: A list of log documents sorted by timestamp descending.
    """

    query = {}
    if event_type:
        query["eventType"] = {"$regex": f"^{event_type}"}   # filters logs by event type prefix
    return list(logs.find(query)            # sorts logs by most recent first
                .sort("timestamp", -1)      # limits the number of returned logs (default = 40)
                .limit(limit))
