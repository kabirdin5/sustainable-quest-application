| **Criteria**                                 | **Where to Find It (File Paths, Links, or Explanations)**                                                                                                                                     |
|---------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Team Standards: Cohesion**                | (your text here)                                                                                                                                                                              |
| **Team Standards: Documentation**           | (your text here)                                                                                                                                                                              |
| **Team Standards: Version Control Workflow**| (your text here)                                                                                                                                                                              |
| **Design & Structure**                      | (your text here)                                                                                                                                                                              |
| **GUI: Clever and Interesting Design**      | (your text here)                                                                                                                                                                              |
| **Testing Documentation**                   | (your text here)                                                                                                                                                                              |
| **Functionality and Features**              | Frontend:<br>Google Maps API & location tracking → `mobile/app/src/main/java/com/example/csc2033androidapp/MapSection.kt`<br>Ktor HTTP Client → `mobile/app/src/main/java/com/example/csc2033androidapp/AuthenticationService.kt`<br>JSON → `mobile/app/src/main/java/com/example/csc2033androidapp/AuthenticationService.kt`, `mobile/app/src/main/java/com/example/csc2033androidapp/VideoUploadService.kt`<br>Gamification → `mobile/app/src/main/java/com/example/csc2033androidapp/LeaderboardSection.kt`, `mobile/app/src/main/java/com/example/csc2033androidapp/ProfileSection.kt`<br>Heatmap Functionality → `mobile/app/src/main/java/com/example/csc2033androidapp/MapSection.kt`, `mobile/app/src/main/java/com/example/csc2033androidapp/HeatmapUtils.kt`, `mobile/app/src/main/java/com/example/csc2033androidapp/HeatmapService.kt`, `mobile/app/src/main/java/com/example/csc2033androidapp/HeatmapData.kt`<br>Edit Map Style → `mobile/app/src/main/java/com/example/csc2033androidapp/MapSection.kt`<br>Android CameraX API → `mobile/app/src/main/java/com/example/csc2033androidapp/CameraSection.kt` |

          


## Contributing - Version Control Workflow
- Please, follow this [commit convention](https://cdn.hashnode.com/res/hashnode/image/upload/v1577374984862/Q7QGKgtEB.png?auto=compress,format&format=webp).
- Be clear and concise in the commit messages.
- Make sure that your pull request is reviewed, unless there is an emergency.

_Thanks and good luck!_  

## Google maps API key

- Create an API key at https://developers.google.com/maps/documentation/android-sdk/get-api-key
- Create a secret.properties file in same directory as local.properties
- Add your API key to this file -> MAPS_API_KEY=YOUR_API_KEY
- Remember to add the secret.properties file to your .gitignore file, Don't want to share your API key publicly!

## Backend API

Base URL: `http://ec2-54-165-7-140.compute-1.amazonaws.com/`.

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
- **Path Parameter:** `user_id`, the MongoDB ObjectID of the user. 
- **Response:** JSON response with user profile info or error.

### `GET /logs`
- **Description:** Retrieves logs from the database.
- **Optional Query Parameters:**
  - `event_type` filter logs by event type.
  - `limit` max number of logs to fetch (default 40, maximum 100).
- **Response:** JSON response with list of logs.

---

## Pytest-Based Unit Testing

Comprehensive unit tests have been written using `pytest` to verify the core functionality of the backend.

### Test Coverage

The test suite covers the following routes and scenarios:

- **`POST /register`**
  - Successful user registration
  - Duplicate email handling
  - Duplicate username handling

- **`POST /login`**
  - Successful login with valid credentials
  - Login failure with incorrect password

- **`POST /trashtypes`**
  - Successful creation of new trash types

- **`GET /trashtypes`**
  - Fetching all available trash types

- **`GET /leaderboard`**
  - Retrieving the top 20 users by points

- **`GET /heatmap`**
  - Retrieving heatmap data based on validated submissions

- **`POST /validate`**
  - Simulated video upload validation using mocked Gemini API and MongoDB interactions

### Mocks

To ensure tests are fast and deterministic, external dependencies are mocked:

- **Gemini API** – Simulated to avoid reliance on external AI services
- **MongoDB operations** – Mocked to isolate unit logic from database behavior

### Location of Tests

All test cases are located in: `backend/tests/test_app.py`.

### Manual Testing (Windows Batch Script)
Description: A .bat script has been added for quick manual testing of the routes using curl.

File: `backend/scripts/test_routes.bat`

Usage:

Start your Flask backend (`python app.py`)

Ensure MongoDB is running

Open terminal and run:
```
cd backend/scripts
test_validate_video.bat
```

The script sends a POST request to all routes with form-data and a local .mp4 file
Note: Ensure that the file path in the .bat script points to an existing .mp4 file on your machine.

For more details on request/response formats, see the backend source code in `backend/src/app.py`.

# Map UI Tests

This directory contains Espresso and Compose UI tests for the Map section of the Trash Rush application.

## Test Structure

The tests are organized into the following classes:

- **MapSectionTest** - Tests the basic UI elements and interactions on the Map screen
- **HeatmapTest** - Tests the heatmap visualization functionality
- **MapNavigationTest** - Tests the navigation between Map screen and other screens
- **HeatmapUtilsTest** - Tests the utility functions for generating and displaying heatmap data
- **HeatmapServiceTest** - Tests the API service for fetching heatmap data
- **TestUtils** - Contains utility functions for testing
- **MapTestSuite** - A test suite that runs all map-related tests

## Running the Tests

### Prerequisites

- Android Studio Electric Eel (2022.1.1) or newer
- An Android device or emulator running API level 21 or higher
- Google Play Services installed on the test device/emulator

### Running All Tests

1. Open the project in Android Studio
2. Right-click on `MapTestSuite` class and select "Run 'MapTestSuite'"
3. Select a connected device or emulator to run the tests on

### Running Individual Tests

1. Open the project in Android Studio
2. Navigate to the specific test class you want to run
3. Right-click on the test class or individual test method and select "Run"

### Running from Command Line

```bash
# Run all tests
./gradlew connectedAndroidTest

# Run a specific test class
./gradlew connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.csc2033androidapp.MapSectionTest
```

## Test Dependencies

The tests use the following key dependencies:

- **AndroidX Test** - Core testing framework
- **Espresso** - UI testing framework
- **JUnit** - Testing annotations and assertions
- **Compose Testing** - UI testing for Jetpack Compose
- **MockK** - Mocking library for Kotlin
- **Ktor Mock Engine** - For mocking HTTP requests

## Notes on Test Stability

1. **Permissions** - The tests automatically handle permission requests by using `GrantPermissionRule`
2. **Idling Resources** - Network calls use idling resources to make tests wait for asynchronous operations
3. **Login Flow** - The tests handle authentication by simulating the login process if needed
4. **Test Fixtures** - Mock data is used for testing heatmap functionality
5. **Hardware Dependencies** - The camera tests don't attempt to record actual videos but focus on navigation testing 
  
