import os
import pytest
import mongomock

# import your Flask app and db module directly
from app import app as flask_app
import db as db_module

@pytest.fixture(scope="session")
def app():
    # put Flask into testing mode
    flask_app.config.update({
        "TESTING": True,
    })
    return flask_app

@pytest.fixture(autouse=True)
def fake_mongo(monkeypatch):
    """
    Replace the real MongoClient with a mongomock client for all tests.
    Also swap out the db, users, trashtypes, submissions objects.
    """
    mock_client = mongomock.MongoClient()
    # override the module-level client, db, and collections
    monkeypatch.setattr(db_module, "client", mock_client)
    monkeypatch.setattr(db_module, "db", mock_client.trash_rush_database)
    monkeypatch.setattr(db_module, "users", mock_client.trash_rush_database.users)
    monkeypatch.setattr(db_module, "trashtypes", mock_client.trash_rush_database.trashtypes)
    monkeypatch.setattr(db_module, "submissions", mock_client.trash_rush_database.submissions)
    return mock_client

@pytest.fixture
def client(app):
    return app.test_client()
