#!/bin/bash

BASE_URL="http://ec2-54-165-7-140.compute-1.amazonaws.com/"

echo "Testing /register"
curl -X POST "$BASE_URL/register" \
  -H "Content-Type: application/json" \
  -d "{\"username\": \"testuser\", \"email\": \"text@gmail.com\", \"password\": \"password123\"}"
echo

echo "Testing /login"
curl -X POST "$BASE_URL/login" \
  -H "Content-Type: application/json" \
  -d '{"usernameEmail": "text@gmail.com", "password": "password123"}'
echo

echo "Testing /user/<user_id>"
curl "$BASE_URL/user/681cda5a297a1719208e12e9"
echo

echo "Testing /trashtypes (POST)"
curl -X POST "$BASE_URL/trashtypes" \
  -H "Content-Type: application/json" \
  -d '{"trashType": "Plastic bottle", "pointReward": 5}'
echo

echo "Testing /trashtypes (GET)"
curl "$BASE_URL/trashtypes"
echo

echo "Testing /leaderboard"
curl "$BASE_URL/leaderboard"
echo

echo "Testing /heatmap"
curl "$BASE_URL/heatmap"
echo

echo "Testing /validate"
curl -X POST "$BASE_URL/validate" \
  -F "video=@backend/tests/picking_up_litter.mp4" \
  -F "user_id=681cda5a297a1719208e12e9" \
  -F "video_length=12" \
  -F "video_format=mp4" \
  -F "video_timestamp=2025-05-01T10:30:00Z" \
  -F "latitude=54.97" \
  -F "longitude=-1.61"
echo