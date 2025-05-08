import pytest
from db import insert_user, find_user_by_email, find_user_by_username_or_email, get_top_users

def test_insert_and_find_user():
    """Test inserting a user and retrieving them by email and username.

        Asserts:
            - User is inserted into the mock database.
            - User can be retrieved by email.
            - User can be retrieved by username.
        """
    # insert_user should write to the mongomock collection
    user_data = {
        "username": "unit_tester",
        "email": "unit@test.com",
        "password": "hashed_pw",
        "points": 42
    }
    insert_user(user_data)

    # now find by email
    fetched = find_user_by_email("unit@test.com")
    assert fetched is not None
    assert fetched["username"] == "unit_tester"

    # and find by username (via the or‐query)
    fetched2 = find_user_by_username_or_email("unit_tester")
    assert fetched2["email"] == "unit@test.com"

def test_get_top_users_ordering():
    """Test that get_top_users returns users sorted by descending points.

        Asserts:
            - Top 3 users are returned.
            - Users are sorted in descending order by points.
        """
    # clear & insert several users with varying points
    for i in range(5):
        insert_user({
            "username": f"user{i}",
            "email": f"{i}@ex.com",
            "password": "pw",
            "points": i
        })

    top3 = get_top_users(limit=3)
    assert len(top3) == 3
    # highest‐points first
    assert [u["points"] for u in top3] == [4, 3, 2]
