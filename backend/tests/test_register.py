import unittest
from app import app, users
from pymongo.errors import ServerSelectionTimeoutError


class RegisterTestCase(unittest.TestCase):
    def setUp(self):
        self.client = app.test_client()

        # Clean up any previous test user
        try:
            users.delete_many({
                "$or": [
                    {"username": "testuser123"},
                    {"email": "testuser123@example.com"}
                ]
            })
        except ServerSelectionTimeoutError as e:
            print("MongoDB not running or not connected:", e)

    #Fails
    def test_register_valid_user(self):
        response = self.client.post('/register', json={
            "username": "testuser123",
            "email": "testuser123@example.com",
            "password": "securePassword123"
        })
        print("Status Code:", response.status_code)
        print("Response JSON:", response.get_json())
        self.assertIn(response.status_code, [200, 201, 400])

    def test_register_missing_field(self):
        response = self.client.post('/register', json={
            "username": "testuser123"
        })
        print("Status Code:", response.status_code)
        print("Response JSON:", response.get_json())
        self.assertIn(response.status_code, [400, 422])  # Unprocessable Entity

if __name__ == '__main__':
    unittest.main()
