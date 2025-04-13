# Use the official Python image with Alpine
FROM python:3.12-alpine3.20

# Set the working directory in the container
WORKDIR /app

# Install system dependencies required for building opencv-python
RUN apk add --no-cache \
    build-base \
    cmake \
    ninja \
    git \
    ffmpeg-dev \
    jpeg-dev \
    zlib-dev \
    libjpeg \
    libpng \
    libwebp \
    tiff-dev \
    openblas-dev \
    python3-dev

# Copy the requirements file into the container
COPY requirements.txt .

# Upgrade pip and install Python dependencies
RUN pip install --upgrade pip setuptools wheel && \
    pip install --no-cache-dir -r requirements.txt

# Copy the rest of the application code into the container
COPY . .

# Expose the port the app runs on
EXPOSE 5000

# Define the command to run the application
CMD ["python", "app.py"]
