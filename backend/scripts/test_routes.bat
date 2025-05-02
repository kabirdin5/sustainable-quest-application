@echo off

echo Testing /register
curl -X POST http://localhost:5000/register ^
  -H "Content-Type: application/json" ^
  -d "{\"username\": \"testuser\", \"email\": \"testuser@example.com\", \"password\": \"password123\"}"
echo.

echo Testing /login
curl -X POST http://localhost:5000/login ^
  -H "Content-Type: application/json" ^
  -d "{\"usernameEmail\": \"testuser@example.com\", \"password\": \"password123\"}"
echo.

echo Testing /trashtypes (POST)
curl -X POST http://localhost:5000/trashtypes ^
  -H "Content-Type: application/json" ^
  -d "{\"trashType\": \"Plastic bottle\", \"pointReward\": 5}"
echo.

echo Testing /leaderboard
curl http://localhost:5000/leaderboard
echo.

echo Testing /heatmap
curl http://localhost:5000/heatmap
echo.

echo Testing /validate
curl -X POST http://localhost:5000/validate -F "video=@\"C:\Users\Mouad\PycharmProjects\CSC2033_Team15_24-25\backend\src\picking up litter on the beach.mp4\"" -F "user_id=6813f8bd2c622ef31ea2f801" -F "video_length=12" -F "video_format=mp4" -F "video_timestamp=2025-05-01T10:30:00Z" -F "latitude=54.97" -F "longitude=-1.61"
echo.

pause