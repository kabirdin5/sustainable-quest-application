import pytest
from datetime import datetime
from models import UserModel, TrashTypeModel

def test_home(client):
    response = client.get('/')
    assert response.status_code == 200
    assert response.get_json()["message"] == "Welcome to Trash Rush Backend!"

def test_register_success(client):
    user_data = {
        "username": "testuser",
        "email": "test@example.com",
        "password": "securepassword123"
    }
    response = client.post('/register', json=user_data)
    assert response.status_code == 201
    assert response.get_json()["message"] == "User created successfully"

def test_register_duplicate_email(client):
    # First, register a user
    user_data = {
        "username": "originaluser",
        "email": "duplicate@example.com",
        "password": "securepassword"
    }
    client.post('/register', json=user_data)

    # Now try to register with same email but different username
    duplicate_data = {
        "username": "anotheruser",
        "email": "duplicate@example.com",  # same email
        "password": "anotherpassword"
    }
    response = client.post('/register', json=duplicate_data)
    assert response.status_code == 400
    assert "Email already registered" in response.get_json()["error"]

def test_login_success(client):
    # First, register the user
    user_data = {
        "username": "testuser",
        "email": "testuser@example.com",
        "password": "securepassword123"
    }
    client.post('/register', json=user_data)

    # Now attempt to login
    login_data = {
        "usernameEmail": "testuser",  # username login
        "password": "securepassword123"
    }
    response = client.post('/login', json=login_data)
    assert response.status_code == 200
    assert response.get_json()["message"] == "Login successful"
    assert "user_id" in response.get_json()

def test_login_failure_wrong_password(client):
    # Register the user
    user_data = {
        "username": "testuser",
        "email": "testuser@example.com",
        "password": "securepassword123"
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
    trash_type_data = {
        "trashType": "Plastic Bottle",
        "pointReward": 10
    }
    response = client.post('/trashtypes', json=trash_type_data)
    assert response.status_code == 201
    assert response.get_json()["message"] == "Trash type added successfully"

def test_leaderboard(client):
    response = client.get('/leaderboard')
    assert response.status_code == 200
    data = response.get_json()
    assert isinstance(data, list)

def test_heatmap(client):
    response = client.get('/heatmap')
    assert response.status_code == 200
    data = response.get_json()
    assert isinstance(data, list)

def test_validate_missing_video_or_user_id(client):
    # /validate route (video validation without video or user_id)
    response = client.post('/validate', data={})  # should be form-data, not JSON
    assert response.status_code == 400
    assert "Missing video or user_id" in response.get_json()["error"]

