| **Criteria**                                 | **Where to Find It (File Paths, Links, or Explanations)**                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               |
|---------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Team Standards: Cohesion**                | (your text here)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| **Team Standards: Documentation**           | (your text here)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| **Team Standards: Version Control Workflow**| (your text here)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| **Design & Structure**                      | (your text here)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| **GUI: Clever and Interesting Design**      | (your text here)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| **Testing Documentation**                   | Scroll to bottom of README                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              |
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

## Front-End Services
### Authentication Service

This file (mobile/app/src/main/java/com/example/csc2033androidapp/AuthenticationService.kt) provides functions for user registration and login using the Ktor HTTP client. It defines data models for the registration request and response, manages the current user session, and configures the HTTP client with JSON serialization.

### HTTP Client Configuration

- Uses the `OkHttp` engine.
- Installs the `ContentNegotiation` plugin with JSON support to ignore unknown keys.
- The client is used for sending registration and login HTTP POST requests.

### Data Models

### UserRegistration

- **Properties:**
  - `username` (String): The user's chosen username.
  - `email` (String): The user's email address.
  - `password` (String): The user's password.
  - `role` (String): Defaults to `"user"`.
  - `totalCompletedTasks` (Int): Defaults to `0`.
  - `points` (Int): Defaults to `0`.
  - `dailyStreak` (Int): Defaults to `0`.
  - `profilePic` (String?): Optional profile picture URL.
  - `registrationDate` (String?): Optional registration date.

### RegistrationResponse

- **Properties:**
  - `message` (String?): Message returned from the registration endpoint.
  - `error` (String?): Error message if registration fails.

### UserManager Object

- Maintains the state of the currently logged in user's ID.
- Accessible for use by other parts of the application.

### Functions

### registerUser

- **Parameters:**
  - `username` (String)
  - `email` (String)
  - `password` (String)
- **Returns:** A `Pair<Boolean, String>` where:
  - `true` indicates registration success.
  - `false` indicates failure along with an associated message.
- **Behaviour:**
  - Constructs a `UserRegistration` object.
  - Sends a POST request to the registration endpoint.
  - Returns a success message if the response status is `HTTP 201` (Created), otherwise returns an error message.

### loginUser

- **Parameters:**
  - `usernameEmail` (String): Can be either a username or email.
  - `password` (String)
- **Returns:** `Boolean` value:
  - `true` if login is successful.
  - `false` otherwise.
- **Behaviour:**
  - Sends a POST request to the login endpoint.
  - Expects a JSON response containing a `user_id` field.
  - Stores the user ID in `UserManager` if successful.
 
## Video Upload Service

This file (mobile/app/src/main/java/com/example/csc2033androidapp/VideoUploadService.kt) contains the logic for uploading videos to the backend server. It defines the `VideoUploader` class, which is responsible for constructing and sending a multipart/form-data HTTP POST request with video metadata and the video file itself.

## VideoUploader Class

- Uses an asynchronous coroutine to perform network operations on the IO dispatcher.
- Maintains error handling via try/catch blocks.
- Utilizes Android’s `MediaMetadataRetriever` to extract video duration.

### suspend fun uploadVideo

- **Parameters:**
  - `videoFile` (File): The video to be uploaded.
  - `userId` (String): The identifier of the current user.
  - `currentLocation` (Location?): Optional current location data.
  - `onUploadComplete` ((ValidationResult) -> Unit): A callback function that receives the validation result.
- **Behavior:**
  - Configures an HTTP connection to send multipart form data.
  - Assembles form fields including user ID, video length, format, timestamp, and optionally geolocation.
  - Writes the video file to the request body.
  - Processes and parses the server response into a `ValidationResult`.
  - Delivers the result on the Main dispatcher to update the UI.

### private fun getVideoLength

- **Parameters:**
  - `videoFile` (File): The video file from which duration is extracted.
- **Behavior:**
  - Uses `MediaMetadataRetriever` to extract and return the video duration in milliseconds.
  - Returns 0 if extraction fails due to an exception.

### Error Handling and Logging

- Network errors and JSON parsing issues are caught and logged.
- In case of errors, a failed `ValidationResult` is returned to the callback.

### Async Programming

- Network upload runs on the IO dispatcher to keep the UI responsive.
- UI-related operations are switched back to the Main dispatcher using `withContext`.

---

# Testing Documentation
There is an associated test table in `backend/tests/Testing_Table.pdf`

## API Testing with Postman

You can test the Trash Rush backend endpoints using the included Postman collection.

### Importing the Postman Collection

1. Open the **Postman app** (desktop or web version).
2. Go to the **"Collections"** tab.
3. Click **"Import"** in the top left.
4. Select **"Upload Files"** and choose the file:
   ```
   TrashRush_EC2_API_Collection.postman_collection.json
   ```
   This json file can be found within `backend/tests`
5. The collection will appear in your sidebar under **"Collections"**.

---

### Using the Collection

Each route in the collection includes the correct:
- HTTP method (`GET`, `POST`)
- Headers (e.g., `Content-Type: application/json`)
- Body (JSON or form-data)
- EC2 base URL:  
  `http://ec2-54-165-7-140.compute-1.amazonaws.com/`

---

### Notes

- For the `/validate` endpoint, you must **manually upload a video file** when sending the request.
- Make sure the `user_id` used in the collection exists in your database.





## Pytest-Based Unit Testing

Comprehensive unit tests have been written using `pytest` to verify the core functionality of the backend.

Unit tests can be found within `backend/tests`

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

## Bash Script: Backend API Route Integration Testing

This script (`backend/scripts/test_routes.sh`) provides a quick way to manually test the core API routes of the Trash Rush backend using `curl`.

### File Location  
`backend/scripts/test_routes.sh`

### What It Does  
The script sends test requests to the following API endpoints:

- `POST /register` – Creates a test user.  
- `POST /login` – Logs in using the test user's credentials.  
- `GET /user/<user_id>` – Retrieves user profile information.  
- `POST /trashtypes` – Adds a new trash type (admin route).  
- `GET /trashtypes` – Fetches all trash types.  
- `GET /leaderboard` – Retrieves the current leaderboard.  
- `GET /heatmap` – Fetches validated heatmap data.  
- `POST /validate` – Uploads and validates a sample litter disposal video.  

### How to Run  

Make sure your backend server is running and MongoDB is active. Then in your terminal, run:

```bash

pwd # Make sure this outputs ~/PycharmProjects/CSC2033_Team15_24-25/
chmod +x test_routes.sh  
./test_routes.sh
```
### Requirements

Replace the hardcoded user_id and video file path (backend/tests/picking_up_litter.mp4) with valid values for your local environment.

Ensure your backend server is hosted at the correct BASE_URL. Update the script if needed.

A test video file must be available at the specified path for the /validate request.

### Output
Each section of the script will output the raw JSON response from the server for debugging and verification purposes.

The script sends a POST request to all routes with form-data and a local .mp4 file
Note: Ensure that the file path in the .bat script points to an existing .mp4 file on your machine.

For more details on request/response formats, see the backend source code in `backend/src/app.py`.

### Manual Testing (Windows Batch Script)
Description: A .bat script has been added for quick manual testing of the routes using curl.

File: `backend/scripts/test_routes.bat`

Usage:

Start your Flask backend (`python app.py`)

Ensure MongoDB is running

Open terminal and run:
```
test_routes.bat
```


# Map UI Tests

This directory `mobile/app/src/androidTest/java/com/example/csc2033androidapp` contains Espresso and Compose UI tests for the Map section of the Trash Rush application.

![img.png](img.png)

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


## CI/CD Pipeline Documentation (Testing)

Our team implemented a full CI/CD workflow using GitHub Actions, with two stages:

---

### CI Pipeline (`.github/workflows/ci.yml`)

**Purpose:**  
Ensures all commits and pull requests to the `main` branch meet code quality, functionality, and deployment standards.

#### Key Steps:

1. **Secrets Check**  
   All Secrets are stored in the GitHub Repo Secrets.

    Verifies that required API keys and credentials are provided (e.g., `GEMINI_API_KEY`, `DOCKER_USERNAME`, `DOCKER_PASSWORD`).

2. **Docker Compose Build & Health Check**  
   - Builds and launches the backend stack (app, MongoDB) via `docker-compose`.  
   - Waits and checks that all containers are running without errors.

3. **Test Automation**  
   Executes Python unit and integration tests using:
   ```bash
   docker-compose run --rm app pytest --maxfail=1 --disable-warnings -q
   ```
4. **Docker Image Build and push**
Builds and pushes the backend container image to Docker Hub:
```bash
docker build -t <user>/trash_rush_app:latest .
docker push <user>/trash_rush_app:latest
```

### CD Pipeline (`.github/workflows/cd.yml`)

**Trigger:**  
Automatically runs when the CI pipeline completes successfully on the `main` branch.

#### Key Steps:

1. **Clean-up of Previous Containers & System State**  
   Stops and removes outdated Docker containers, images, and volumes.

2. **Pull Latest Docker Image**  
   Pulls the newly built image from Docker Hub.

3. **Deployment via Docker Compose**  
   Spins up the application using the latest image:
   ```bash
   docker-compose up -d --build
   ```
4. **Environment Configuration**  
Injects environment variables securely at runtime (e.g., GEMINI_API_KEY).




