import unittest
from app import app

class LoginTestCase(unittest.TestCase):
    def setUp(self):
        self.client = app.test_client()

    #Failed test plan
    def test_login_with_invalid_credentials(self):
        response = self.client.post('/login', json={
            "usernameEmail": "nonexistent@example.com",
            "password": "wrongpassword"
        })
        self.assertEqual(response.status_code, 401)

    def test_login_missing_fields(self):
        response = self.client.post('/login', json={})
        self.assertEqual(response.status_code, 400)

    #Implement functionality when we have logins in the db
    def test_login_with_valid_credentials(self):
        pass

if __name__ == '__main__':
    unittest.main()
