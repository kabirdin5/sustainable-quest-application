import pytest
from models import UserModel, TrashTypeModel

import io
from unittest.mock import patch, MagicMock

# Test the root '/' route for successful response and correct welcome message.
def test_home(client):
    """Test the root route returns expected welcome message.

    Args:
        client: Flask test client.

    Asserts:
        - Status code is 200.
        - JSON response contains welcome message.
    """
    response = client.get('/')
    assert response.status_code == 200
    assert response.get_json()["message"] == "Welcome to Trash Rush Backend!"

# Test successful user registration with valid input.
def test_register_success(client):
    """Test successful user registration.

    Args:
        client: Flask test client.

    Asserts:
        - Status code is 201.
        - JSON response indicates user was created.
    """
    user_data = {
        "username": "testuser",
        "email": "test@example.com",
        "password": "securepassword123",
    }
    response = client.post('/register', json=user_data)
    assert response.status_code == 201
    assert response.get_json()["message"] == "User created successfully."

def test_register_duplicate_email(client):
    """Test registration fails when email is already registered.

    Args:
        client: Flask test client.

    Asserts:
        - Status code is 400.
        - Error message indicates duplicate email.
    """
    # First, register a user
    user_data = {
        "username": "originaluser",
        "email": "duplicate@example.com",
        "password": "securepassword",
    }
    client.post('/register', json=user_data)

    # Now try to register with same email but different username
    duplicate_data = {
        "username": "anotheruser",
        "email": "duplicate@example.com",  # same email
        "password": "anotherpassword",
    }
    response = client.post('/register', json=duplicate_data)
    assert response.status_code == 400
    assert "Email already registered" in response.get_json()["error"]

def test_login_success(client):
    """Test user can log in with valid credentials.

      Args:
          client: Flask test client.

      Asserts:
          - Status code is 200.
          - JSON response contains login success message and user ID.
      """
    # First, register the user
    user_data = {
        "username": "testuser",
        "email": "testuser@example.com",
        "password": "securepassword123",
    }
    client.post('/register', json=user_data)

    # Now attempt to log in
    login_data = {
        "usernameEmail": "testuser",  # username login
        "password": "securepassword123"
    }
    response = client.post('/login', json=login_data)
    assert response.status_code == 200
    assert response.get_json()["message"] == "Login successful"
    assert "user_id" in response.get_json()

def test_login_failure_wrong_password(client):
    """Test login fails with incorrect password.

    Args:
        client: Flask test client.

    Asserts:
        - Status code is 401.
        - JSON response includes 'Invalid credentials' error.
    """
    # Register the user
    user_data = {
        "username": "testuser",
        "email": "testuser@example.com",
        "password": "securepassword123",
    }
    client.post('/register', json=user_data)

    # Attempt login with wrong password
    login_data = {
        "usernameEmail": "testuser",
        "password": "wrongpassword"
    }
    response = client.post('/login', json=login_data)
    assert response.status_code == 401
    assert "Invalid credentials" in response.get_json()["error"]

def test_create_trash_type(client):
    """Test creating a new trash type.

    Args:
        client: Flask test client.

    Asserts:
        - Status code is 201.
        - Response message confirms creation.
    """
    trash_type_data = {
        "trashType": "Plastic Bottle",
        "pointReward": 10
    }
    response = client.post('/trashtypes', json=trash_type_data)
    assert response.status_code == 201
    assert response.get_json()["message"] == "Trash type added successfully"

def test_leaderboard(client):
    """Test the leaderboard endpoint returns a list.

      Args:
          client: Flask test client.

      Asserts:
          - Status code is 200.
          - Response is a list.
      """
    response = client.get('/leaderboard')
    assert response.status_code == 200
    data = response.get_json()
    assert isinstance(data, list)

def test_heatmap(client):
    """Test the heatmap endpoint returns a list.

       Args:
           client: Flask test client.

       Asserts:
           - Status code is 200.
           - Response is a list.
       """
    response = client.get('/heatmap')
    assert response.status_code == 200
    data = response.get_json()
    assert isinstance(data, list)

def test_validate_missing_video_or_user_id(client):
    """Test /validate fails when video or user_id is missing.

       Args:
           client: Flask test client.

       Asserts:
           - Status code is 400.
           - Error message explains missing fields.
       """
    # /validate route (video validation without video or user_id)
    response = client.post('/validate', data={})  # should be form-data, not JSON
    assert response.status_code == 400
    assert "Missing video or user_id" in response.get_json()["error"]

def test_register_duplicate_username(client):
    """Test registration fails with duplicate username.

        Args:
            client: Flask test client.

        Asserts:
            - Status code is 400.
            - Response contains username taken error.
        """
    # First register user
    user_data = {
        "username": "duplicateuser",
        "email": "unique@example.com",
        "password": "testpass",
    }
    client.post('/register', json=user_data)

    # Now try to register with same username but different email
    duplicate_data = {
        "username": "duplicateuser",
        "email": "another@example.com",
        "password": "testpass2",
    }

    response = client.post('/register', json=duplicate_data)
    assert response.status_code == 400
    assert "Username is taken" in response.get_json()["error"]

def test_trash_types_get(client):
    """Test GET /trashtypes returns trash types list.

        Args:
            client: Flask test client.

        Asserts:
            - Status code is 200.
            - Response is a list.
        """
    response = client.get('/trashtypes')
    assert response.status_code == 200
    assert isinstance(response.get_json(), list)


def test_validate_video_success(client):
    """
    Unit test for the /validate route using a mocked video upload and mocked Gemini + DB behavior.

    This test verifies:
     the /validate route works correctly when given valid form-data input.
     JSON response structure and point scoring logic behaves as expected.
     The route handles video saving, Gemini classification, DB scoring, and user point updates — all via mocks.

    Note:
    - This is a unit test, not an integration test.
    - It does not validate real video content, call the Gemini API, or analyze frames.
    - The `video` input is a fake in-memory file, and all AI/DB logic is mocked to isolate backend flow.

    To test Gemini AI frame analysis and actual model outputs, use a real video and write a separate integration test.

    Returns:
        Assert-based success if response matches expected values.
    """
    fake_video = io.BytesIO(b"fake video content")
    fake_video.name = "test.mp4"

    data = {
        "video": (fake_video, "test.mp4"),
        "user_id": "6813f8bd2c622ef31ea2f801",
        "video_length": "12",
        "video_format": "mp4",
        "video_timestamp": "2025-05-01T10:30:00Z",
        "latitude": "54.97",
        "longitude": "-1.61"
    }

    mock_cursor = MagicMock()
    mock_cursor.sort.return_value.limit.return_value = []

    with patch("app.validate_video_task", return_value="Task Completed"), \
        patch("app.detect_dominant_trash_type", return_value="Plastic bottle"), \
        patch("app.trashtypes.find", return_value=[
            {"trashType": "Plastic bottle", "pointReward": 5}
        ]), \
        patch("app.trashtypes.insert_one"), \
        patch("app.insert_submission"), \
        patch("app.update_user_points_on_submission"):
        
        response = client.post("/validate", content_type="multipart/form-data", data=data)

    assert response.status_code == 200
    json_data = response.get_json()
    assert json_data["validation_result"] == "Task Completed"
    assert "trash_type" in json_data
    assert isinstance(json_data["points_awarded"], int)
