from pydantic import BaseModel, EmailStr, Field
from typing import List, Optional, Literal
from datetime import datetime

class UserModel(BaseModel):
    username: str
    email: EmailStr
    password: str
    role: str = "user"
    totalCompletedTasks: int = 0
    points: int = 0
    dailyStreak: int = 0
    profilePic: Optional[str] = None
    registrationDate: Optional[datetime] = None

class TrashTypeModel(BaseModel):
    trashType: str
    pointReward: int

class GeoJSONPoint(BaseModel):
    type: Literal["Point"] = "Point"
    coordinates: List[float]  # [longitude, latitude]

class VideoMetaData(BaseModel):
    videoLength: float
    videoFormat: str
    location: GeoJSONPoint
    videoTimestamp: datetime

class SubmissionModel(BaseModel):
    user_id: str
    videoMetaData: VideoMetaData
    submissionStatus: str = "pending"
    submissionTimestamp: datetime
    validationTimestamp: Optional[datetime] = None
    pointsAwarded: Optional[int] = 0

class LogModel(BaseModel):
    eventType: Literal[
        "video_submission_outcome",
        "video_submission_failed",
        "user_registration_success",
        "user_registration_failed"
    ]
    message: str
    metadata: Optional[dict] = None
    timestamp: datetime