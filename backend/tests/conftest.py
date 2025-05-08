import os, sys
import pytest
import mongomock

# === make src/ importable ===
HERE = os.path.dirname(__file__)  # .../backend/tests
SRC = os.path.abspath(os.path.join(HERE, "..", "src"))
sys.path.insert(0, SRC)

# now imports like `from app import app` will load src/app.py
from app import app as flask_app
import db as db_module

@pytest.fixture(scope="session")
def app():
    """Configure the Flask app for testing.

    Returns:
        Flask app with TESTING config enabled.
    """
    flask_app.config.update({"TESTING": True})
    return flask_app

@pytest.fixture(autouse=True)
def fake_mongo(monkeypatch):
    """Automatically mock MongoDB collections for all tests.

    This uses mongomock to simulate a MongoDB client and
    patches the db module references to use it instead.

    Args:
        monkeypatch: Pytest's monkeypatch utility.

    Returns:
        A mocked MongoDB client with in-memory database.
    """
    mock_client = mongomock.MongoClient()
    monkeypatch.setattr(db_module, "client",      mock_client)
    monkeypatch.setattr(db_module, "db",          mock_client.trash_rush_database)
    monkeypatch.setattr(db_module, "users",       mock_client.trash_rush_database.users)
    monkeypatch.setattr(db_module, "trashtypes",  mock_client.trash_rush_database.trashtypes)
    monkeypatch.setattr(db_module, "submissions", mock_client.trash_rush_database.submissions)
    monkeypatch.setattr(db_module, "logs",        mock_client.trash_rush_database.logs)
    return mock_client

@pytest.fixture
def client(app):
    """Provide a test client for the Flask app.

    Args:
        app: Flask app fixture.

    Returns:
        A Flask test client instance.
    """
    return app.test_client()
