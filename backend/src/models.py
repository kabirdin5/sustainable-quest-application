"""
Pydantic models for users, trash types, submissions, and logs.
"""

from pydantic import BaseModel, EmailStr
from typing import List, Optional, Literal
from datetime import datetime

class UserModel(BaseModel):
    """
    Represents a user account in the system.

    Attributes:
        username (str): Unique username for the user.
        email (EmailStr): Unique email address of the user.
        password (str): Hashed password.
        role (str): Role of the user ('user' by default, can also be 'sec_admin').
        totalCompletedTasks (int): Total number of tasks the user has completed.
        points (int): Total points earned by the user.
        dailyStreak (int): Count of consecutive days the user has thrown away trash.
        profilePic (Optional[str]): URL or path to the user’s profile picture.
        registrationDate (Optional[datetime]): Date when the user registered.
    """

    username: str
    email: EmailStr
    password: str
    role: Literal["user", "sec_admin"] = "user"
    totalCompletedTasks: int = 0
    points: int = 0
    dailyStreak: int = 0
    profilePic: Optional[str] = 'profile_icon.png'
    mapStyle: Optional[str] = 'map_style_original.json'
    registrationDate: Optional[datetime] = None

class TrashTypeModel(BaseModel):
    """
    Represents a type of trash item that can be identified and rewarded.

    Attributes:
        trashType (str): Name of the trash type (e.g. 'Plastic Bottle').
        pointReward (int): Points awarded when this trash type is submitted.
    """

    trashType: str
    pointReward: int

class GeoJSONPoint(BaseModel):
    """
    Represents a geographic point in GeoJSON format.

    Attributes:
        type (Literal["Point"]): Fixed value 'Point' indicating the GeoJSON type.
        coordinates (List[float]): Coordinates as [longitude, latitude].
    """

    type: Literal["Point"] = "Point"
    coordinates: List[float]  # [longitude, latitude]

class VideoMetaData(BaseModel):
    """
    Contains metadata about a submitted video.

    Attributes:
        videoLength (float): Length of the video in seconds.
        videoFormat (str): Format of the video file (e.g. 'mp4').
        location (GeoJSONPoint): Geographic location where the video was taken.
        videoTimestamp (datetime): Timestamp when the video was recorded.
    """

    videoLength: float
    videoFormat: str
    location: GeoJSONPoint
    videoTimestamp: datetime

class SubmissionModel(BaseModel):
    """
    Represents a video submission by a user.

    Attributes:
        user_id (str): ID of the user who submitted the video.
        videoMetaData (VideoMetaData): Metadata about the submitted video.
        submissionStatus (str): Status of the submission ('approved', 'rejected').
        submissionTimestamp (datetime): Time when the submission was made.
        validationTimestamp (Optional[datetime]): Time when the submission was validated.
        pointsAwarded (Optional[int]): Points awarded for the submission.
    """

    user_id: str
    videoMetaData: VideoMetaData
    submissionStatus: str = "rejected"
    submissionTimestamp: datetime
    validationTimestamp: Optional[datetime] = None
    pointsAwarded: Optional[int] = 0

class LogModel(BaseModel):
    """
    Represents a log entry for system events.

    Attributes:
        eventType (Literal): Type of event (e.g., 'video_submission_outcome', 'user_registration_success').
        message (str): Human-readable description of the event.
        metadata (Optional[dict]): Additional metadata related to the event.
        timestamp (datetime): Time when the event occurred.
    """

    eventType: Literal[
        "video_submission_outcome",
        "video_submission_failed",
        "user_registration_success",
        "user_registration_failed"
    ]
    message: str
    metadata: Optional[dict] = None
    timestamp: datetime