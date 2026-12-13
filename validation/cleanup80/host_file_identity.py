"""Test-only fresh no-follow file identity server; CLOSE exits harmlessly."""
import base64
import os
import sys

for line in sys.stdin:
    request = line.strip()
    if request == "CLOSE":
        break
    try:
        path = base64.b64decode(request, validate=True).decode("utf-8")
        value = os.stat(path, follow_symlinks=False)
        if value.st_ino <= 0:
            raise OSError("inode unavailable")
        print(str(value.st_dev) + ":" + str(value.st_ino), flush=True)
    except (OSError, ValueError, UnicodeError) as failure:
        print("ERROR:" + type(failure).__name__, flush=True)
