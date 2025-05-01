import difflib


def fuzzy_match_trash_type(trash_type, existing_trash_types, threshold=0.75):
    match = difflib.get_close_matches(trash_type, existing_trash_types, n=1, cutoff=threshold)
    return match[0] if match else None