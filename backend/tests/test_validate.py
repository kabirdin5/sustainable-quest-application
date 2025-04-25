import unittest
from unittest.mock import patch
from app import app

class ValidateTestCase(unittest.TestCase):
    def setUp(self):
        self.client = app.test_client()

    @patch('app.validate_video_task')
    def test_validate_mocked(self, mock_validate):
        mock_validate.return_value = "Task Completed"
        response = self.client.post('/validate', json={
            "video_path": "backend/fake_video.mp4"
        })
        self.assertEqual(response.status_code, 200)
        self.assertIn("validation_result", response.get_json())

if __name__ == '__main__':
    unittest.main()
