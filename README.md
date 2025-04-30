## Contributing
- Please, follow this [commit convention](https://cdn.hashnode.com/res/hashnode/image/upload/v1577374984862/Q7QGKgtEB.png?auto=compress,format&format=webp).
- Be clear and concise in the commit messages.
- Make sure that your pull request is viewed, unless there is an emergency.

_Thanks and good luck!_  

## Google maps API key

- Create an API key at https://developers.google.com/maps/documentation/android-sdk/get-api-key
- Create a secret.properties file in same directory as local.properties
- Add your API key to this file -> MAPS_API_KEY=YOUR_API_KEY
- Remember to add the secret.properties file to your .gitignore file, Don't want to share your API key publicly!

## Backend API

Base URL: `http://ec2-98-82-3-82.compute-1.amazonaws.com/`.

Below are the available backend API routes for the Trash Rush application:

### `GET /`
- **Description:** Welcome message for the Trash Rush Backend.

### `GET, POST /validate`
- **Description:** Validates if a video shows completion of any litter disposal task (without a specific assigned task).
- **Request (Form-Data):**
  - `video`: Uploaded video file.
  - `user_id`: ID of the user submitting.
  - `video_length`: (Optional) Length of the video in seconds.
  - `video_format`: (Optional) Format of the video (e.g., 'mp4').
  - `video_timestamp`: (Optional) ISO timestamp of when the video was taken.
  - `latitude`: Latitude coordinate.
  - `longitude`: Longitude coordinate.
- **Response:** JSON indicating if the litter disposal task was completed.
  - On success:
    ```json
    {
      "validation_result": "Task Completed"
    }
    ```
  - Otherwise:
    ```json
    {
      "validation_result": "Task Not Completed"
    }
    ```
  - On client error (e.g., missing video or user_id):
    ```json
    {
      "error": "Missing video or user_id"
    }
    ```
  - On server error:
    ```json
    {
      "error": "Unexpected error",
      "details": "<error details>"
    }
    ```

### `POST /register`
- **Description:** Registers a new user account.
- **Request Body:** `{ "username": "<username>", "email": "<email>", "password": "<plaintextPassword>" }`
- **Response:** JSON with success or error message.

### `POST /login`
- **Description:** Logs in a user using email or username and password.
- **Request Body:** `{ "usernameEmail": "<username or email>", "password": "<plaintextPassword>" }`
- **Response:** JSON with login status and user info.

### `POST /trashtypes`
- **Description:** Creates a new trash type (admin/system function).
- **Request Body:** `{ "trashType": "<string>", "pointReward": <integer> }`
- **Response:** JSON with success or error message.

### `GET /leaderboard`
- **Description:** Returns a leaderboard of top 20 users sorted by points.
- **Response:** JSON array of user leaderboard data.

### `GET /heatmap`
- **Description:** Returns location-based heatmap data based on approved submissions.
- **Response:** JSON with heatmap data.

### `GET /user`
- **Description:** Retrieves user profile information by user_id.
- **Response:** JSON response with user profile info or error.

---

For more details on request/response formats, see the backend source code in `backend/src/app.py`.
  
