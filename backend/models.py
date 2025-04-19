from pydantic import BaseModel, EmailStr, Field
from typing import List, Optional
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
    type: str = Field(default="Point", const=True)
    coordinates: List[float]  # [longitude, latitude]

class VideoMetaData(BaseModel):
    videoLength: float
    videoFormat: str
    location: GeoJSONPoint
    videoTimestamp: datetimes

class SubmissionModel(BaseModel):
    user_id: str
    videoMetaData: VideoMetaData
    submissionStatus: str = "pending"
    submissionTimestamp: datetime
    validationTimestamp: Optional[datetime] = None
    pointsAwarded: Optional[int] = 0
