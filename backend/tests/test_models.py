import pytest
from models import UserModel, TrashTypeModel, GeoJSONPoint, VideoMetaData, SubmissionModel
from pydantic import ValidationError
from datetime import datetime, timezone

def test_user_model_defaults_and_types():
    """Test default values and validation in UserModel.

       Asserts:
           - Default role is 'user'.
           - Default points is 0.
           - Invalid email raises ValidationError.
       """
    u = UserModel(username="alice", email="a@b.com", password="pw")
    # defaults
    assert u.role == "user"
    assert u.points == 0

    # invalid email should raise
    with pytest.raises(ValidationError):
        UserModel(username="bob", email="not-an-email", password="pw")

def test_trash_type_model_rejects_bad_reward():
    """Test that TrashTypeModel rejects non-integer pointReward.

        Asserts:
            - ValidationError is raised for non-integer reward.
        """
    # pointReward must be int
    with pytest.raises(ValidationError):
        TrashTypeModel(trashType="can", pointReward="lots")

def test_geojson_and_video_metadata():
    """Test GeoJSONPoint and VideoMetaData schema validation.

        Asserts:
            - Valid GeoJSONPoint returns correct type.
            - Invalid GeoJSONPoint type raises ValidationError.
            - Valid VideoMetaData accepts GeoJSONPoint and timestamp.
        """
    pt = GeoJSONPoint(coordinates=[12.3, 45.6])
    assert pt.type == "Point"
    # wrong 'type' literal
    with pytest.raises(ValidationError):
        GeoJSONPoint(type="LineString", coordinates=[0,0])

    # valid VideoMetaData
    ts = datetime.now(timezone.utc)
    v = VideoMetaData(
        videoLength=3.14,
        videoFormat="mp4",
        location=pt,
        videoTimestamp=ts
    )
    assert v.location == pt

def test_submission_requires_timestamps():
    """Test that SubmissionModel requires a submissionTimestamp field.

        Asserts:
            - ValidationError is raised if submissionTimestamp is missing.
        """
    pt = GeoJSONPoint(coordinates=[0,0])
    with pytest.raises(ValidationError):
        # missing submissionTimestamp
        SubmissionModel(
            user_id="1",
            videoMetaData=VideoMetaData(
                videoLength=1.0,
                videoFormat="mov",
                location=pt,
                videoTimestamp=datetime.now(timezone.utc)
            ),
            # submissionTimestamp omitted
        )
