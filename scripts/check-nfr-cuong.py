import json
import runpy
from pathlib import Path
from uuid import uuid4

demo = runpy.run_path(str(Path(__file__).with_name("check-demo.py")))
client = demo["Client"]("http://127.0.0.1:8181/api/v1")
mock = demo["Client"]("http://127.0.0.1:8191", csrf_required=False)
client.login("24020052")
client.call(
    "PUT",
    "/profile",
    {
        "skills": ["Data analysis"],
        "experiences": "Prior project",
        "researchInterests": ["IoT"],
        "phoneNumber": "0900000001",
    },
    multipart=True,
)
baseline = client.call("POST", "/profile/sync")
assert baseline["gpa"] and "Data analysis" in baseline["skills_json"]
valid = {"className": "QA", "academicYear": "2024-2028", "gpa": 3.5, "cpa": 3.5}
for label, response in [
    ("503", {"status": 503}),
    ("404", {"status": 404}),
    ("delay_5000ms", {"status": 200, "fixedDelayMilliseconds": 5000, "jsonBody": valid}),
    ("missing_fields", {"status": 200, "jsonBody": {"academicYear": "2024-2028"}}),
]:
    ident = str(uuid4())
    mapping = {
        "id": ident,
        "priority": 1,
        "request": {"method": "GET", "urlPath": "/university/students/24020052/academic"},
        "response": response,
    }
    mock.call("POST", "/__admin/mappings", mapping, expected=201)
    try:
        profile = client.call("POST", "/profile/sync")
        warning = profile.pop("warning", "")
        unchanged = profile == baseline == client.call("GET", "/profile")
        print(
            json.dumps(
                {
                    "case": label,
                    "http": 200,
                    "warning": warning,
                    "unchanged": unchanged,
                    "pass": bool(warning and unchanged),
                },
                ensure_ascii=False,
            )
        )
    finally:
        mock.call("DELETE", "/__admin/mappings/" + ident)
