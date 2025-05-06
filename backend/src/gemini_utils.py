import base64
import os
import cv2
from google import genai as genai_client_sdk
import google.generativeai as genai_vision_sdk
from PIL import Image
from google.genai import types, client
import json


api_key = os.getenv("GEMINI_API_KEY")
if api_key:
    genai_vision_sdk.configure(api_key=api_key)
else:
    print("Warning: GEMINI_API_KEY not found. Some functionality may not work.")


def AIOutput(prompt_array: list, temperature: float = 0.3, maxOutputTokens: int = 30):
    """
        Generates AI output using Gemini API based on the provided prompt array.

        This function sends a request to the Gemini API with configurable
        generation parameters like temperature and max output tokens.

        Args:
            prompt_array (list): List of strings or content blocks used as the prompt for the model.
            temperature (float, optional): Controls randomness in the model output.
                - 0 = deterministic output
                - 1 = highly random output
                Defaults to 0.3.
            maxOutputTokens (int, optional): Maximum number of tokens the model can generate.
                Defaults to 30.

        Returns:
            None: The function directly invokes the Gemini API to generate content.
            (Consider returning the response in future versions for better flexibility.)
    """

    api_key = os.getenv('GEMINI_API_KEY')

    if not api_key:
        return ({"error": "Gemini API key not found"}), 500

    client = genai_client_sdk.Client(api_key=api_key)
    if not isinstance(prompt_array, list):
        prompt_array = [prompt_array]

    response = client.models.generate_content(
        model="gemini-2.0-flash",
        contents= prompt_array,
        config=types.GenerateContentConfig(
            temperature=temperature,  # Controls randomness of output (0 for deterministic)
            stopSequences=["."],
            maxOutputTokens= maxOutputTokens,
            topK=1,  # Consider top K word choices
            topP=1.0
        )
    )
    return response.text


def extract_key_frames(video_path, frame_interval = 30):
    """
       Extracts key frames from a video at a specified interval.

       Args:
           video_path (str): Path to the video file.
           frame_interval (int, optional): Extracts one frame every `frame_interval` frames.
                                           Defaults to 30.

       Returns:
           list: List of file paths to the extracted frame images saved locally.
    """
    vidcap = cv2.VideoCapture(video_path)
    frames = []
    success, image = vidcap.read()
    count = 0
    while success:
        if count % frame_interval == 0:
            frame_path = f"temp_frame_{count}.jpg"
            cv2.imwrite(frame_path, image)
            frames.append(frame_path)
        success, image = vidcap.read()
        count += 1
    return frames

def image_to_base64(image_path):
    """
        Converts an image file to a Base64 encoded string.

        Args:
            image_path (str): Path to the image file.

        Returns:
            str: Base64 encoded string representation of the image.
    """
    with open(image_path, "rb") as image_file:
        return base64.b64encode(image_file.read()).decode('utf-8')

def validate_video_task(video_path, assigned_task = None):
    """
        Validates whether a video shows completion of a specific task using Gemini AI.

        This function:
            1. Extracts key frames from the video.
            2. Converts frames to Base64.
            3. Sends the images and task prompt to Gemini AI for validation.
            4. Returns whether the task was completed based on the AI's response.

        Args:
            video_path (str): Path to the video file.
            assigned_task (str): Description of the task to validate (e.g., "recycling a can").

        Returns:
            str: "Task Completed" if Gemini AI detects task completion, else "Task Not Completed".
    """
    os.makedirs("temp_frames", exist_ok=True)
    frames = extract_key_frames(video_path, frame_interval=10)
    images_base64 = [image_to_base64(frame) for frame in frames]

    genai_vision_sdk.configure(api_key=os.getenv("GEMINI_API_KEY"))
    model = genai_vision_sdk.GenerativeModel("gemini-1.5-flash")

    if assigned_task:
        prompt = (
            f"Do these images show someone completing the assigned task: '{assigned_task}'? "
            "Respond strictly with JSON: { \"taskCompleted\": true } or { \"taskCompleted\": false }. "
            "Nothing else."
        )
    else:
        prompt = (
            "Analyze the attached frames carefully. Determine if any object was thrown into a trash bin or dropped intentionally into a disposal area. "
            "Respond strictly in JSON: { \"litterDisposed\": true } or { \"litterDisposed\": false }. "
            "Only respond with JSON. Be strict but don't require a perfect view — realistic human judgement should apply."
        )

    response = model.generate_content(
        contents=[
            {"role": "user", "parts": [{"text": prompt}] +
             [{"inline_data": {"mime_type": "image/jpeg", "data": img}} for img in images_base64]}
        ]
    )

    try:
        reply = response.text.strip()
        print("Raw reply from Gemini:\n", reply)

        # Remove Markdown formatting
        if reply.startswith("```json"):
            reply = reply[7:]
        if reply.endswith("```"):
            reply = reply[:-3]
        reply = reply.strip()

        print("Cleaned reply:\n", reply)

    except AttributeError:
        print("Warning: Gemini response has no .text attribute. Full response:")
        print(response)
        for frame in frames:
            os.remove(frame)
        return "Task Not Completed"

    for frame in frames:
        os.remove(frame)

    try:
        result_json = json.loads(reply)
        print("Result JSON:\n", result_json)

        if assigned_task:
            return "Task Completed" if result_json.get("taskCompleted") else "Task Not Completed"
        else:
            return "Task Completed" if result_json.get("litterDisposed") else "Task Not Completed"
    except json.JSONDecodeError:
        print("Warning: Failed to parse Gemini reply as JSON. Cleaned reply:", reply)
        return "Task Not Completed"



def detect_dominant_trash_type(video_path: str) -> str:
    """
    Prompts Gemini to identify the most dominant trash type in a video.

    Returns:
        str: One of the expected trash types as predicted by Gemini.
    """
    os.makedirs("temp_frames", exist_ok=True)
    frames = extract_key_frames(video_path, frame_interval=10)
    images_base64 = [image_to_base64(frame) for frame in frames]

    prompt = (
        "From these images, pick only ONE most dominant trash type from this list: "
        "['Drinks can', 'Plastic bottle', 'Glass bottle', 'Paper', 'Plastic bag', 'Food wrapper'].\n"
        "Respond with only that one category name. Do not list multiple items. Do not explain."
    )

    model = genai_vision_sdk.GenerativeModel("gemini-1.5-flash")

    response = model.generate_content(
        contents=[
            {"role": "user", "parts": [{"text": prompt}] +
                                      [{"inline_data": {"mime_type": "image/jpeg", "data": img}} for img in
                                       images_base64]}
        ]
    )

    for frame in frames:
        os.remove(frame)

    try:
        reply = response.text.strip()
        if reply.startswith("```json") or reply.startswith("```"):
            reply = reply.split("```")[1].strip()
        return reply
    except Exception:
        return "Unknown"


def assign_points_for_trash_type(trash_type: str) -> int:
    """
    Asks Gemini to assign a point value for a new trash type and extracts a valid score (1-10).

    Args:
        trash_type (str): The name of the detected trash item.

    Returns:
        int: Point value between 1 and 10.
    """
    prompt = [
        f"Assign a point score (1-10) for disposing of: {trash_type}. ONLY respond with the number. Do not explain. Do not list alternatives."
    ]
    score_text = AIOutput(prompt).strip()
    score_line = score_text.splitlines()[0]  # first line only
    digits = ''.join(filter(str.isdigit, score_line))
    try:
        score = int(digits)
        return max(1, min(score, 10))  # Clamp between 1 and 10
    except ValueError:
        return 1  # fallback in case of unexpected response