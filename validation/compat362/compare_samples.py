#!/usr/bin/env python3
"""Read-only byte comparisons of 362000 bundles and previously reviewed fixtures."""
from pathlib import Path
import hashlib
import json

BASE = Path(__file__).resolve().parent
ROOT = BASE.parent.parent
WORKSPACE = ROOT.parents[3]
EVIDENCE = ROOT.parents[1] / "evidence"


def digest(data):
    return hashlib.sha256(data).hexdigest()


def comparisons():
    pairs = [
        (EVIDENCE / "builtin-dial-362000.js", WORKSPACE / "downloads/mi-fitness-build/dial-current.js"),
        (EVIDENCE / "builtin-common-362000.js", WORKSPACE / "downloads/download-only-js/builtin-common-361000.js"),
        (EVIDENCE / "builtin-common-362000.js", WORKSPACE / "downloads/mi-fitness-build/common-original.js"),
        (EVIDENCE / "builtin-common-362000.js", WORKSPACE / "downloads/0.6.4-diagnosis/js/builtin-common-359002.js"),
    ]
    rows = []
    for new, old in pairs:
        a, b = new.read_bytes(), old.read_bytes()
        rows.append(dict(new=str(new), newBytes=len(a), newSha256=digest(a),
                         reviewed=str(old), reviewedBytes=len(b), reviewedSha256=digest(b),
                         byteIdentical=a == b,
                         firstDifferingByte=None if a == b else next((i for i, (x, y) in enumerate(zip(a, b)) if x != y), min(len(a), len(b)))))
    return rows


if __name__ == "__main__":
    print(json.dumps(comparisons(), ensure_ascii=False, indent=2))
