import unittest
from app import app

class LeaderboardTestCase(unittest.TestCase):
    def setUp(self):
        self.client = app.test_client()

    def test_leaderboard_returns_json(self):
        response = self.client.get('/leaderboard')
        self.assertEqual(response.status_code, 200)
        self.assertTrue(response.is_json)

if __name__ == '__main__':
    unittest.main()
