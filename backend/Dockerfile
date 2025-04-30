# Use official slim Python base
FROM python:3.12-slim

WORKDIR /app

# Install runtime dependencies (no build tools needed)
RUN apt-get update && apt-get install -y --no-install-recommends \
    ffmpeg \
    libsm6 \
    libxext6 \
    libgl1 \
    && rm -rf /var/lib/apt/lists/*

# Copy requirements and install with binary-only flag
COPY requirements.txt .

ENV PIP_ONLY_BINARY=opencv-python-headless

ENV PIP_NO_CACHE_DIR=1

RUN pip install --upgrade pip setuptools wheel && \
    pip install -r requirements.txt && \
    rm -rf /root/.cache/pip /tmp/*

COPY . .

# Force unbuffered output
ENV PYTHONUNBUFFERED=1

EXPOSE 5000

CMD ["python", "app.py"]
