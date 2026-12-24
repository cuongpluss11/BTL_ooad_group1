"""Run from the repository root against Dung's freshly seeded QA stack."""

from datetime import datetime, timedelta
import json
from pathlib import Path
import runpy
import argparse
from uuid import uuid4

demo = runpy.run_path(str(Path(__file__).with_name("check-demo.py")))
Client, wait, zone = (demo[key] for key in ("Client", "wait_for", "VIETNAM"))
admin = Client("http://127.0.0.1:8183/api/v1")
student = Client(admin.base)
mock = Client("http://127.0.0.1:8293", csrf_required=False)


def sql(query):
    return demo["mysql"]("nckh-qa-dung", query).strip()


def record(case, **observations):
    print(json.dumps({"case": case, **observations}, ensure_ascii=False), flush=True)


def tasks(shift, state):
    return next(
        (
            item
            for item in admin.call("GET", "/admin/faculty-sync")
            if item["shift_id"] == shift and item["status"] == state
        ),
        None,
    )


def observed(shift, state, timeout=60):
    return wait(lambda: tasks(shift, state), timeout)


def create_shift(name, topics=()):
    now = datetime.now(zone).replace(microsecond=0, tzinfo=None)
    opens, closes = (now + timedelta(seconds=s) for s in (4, 10))
    shift = admin.call(
        "POST",
        "/admin/shifts",
        {
            "periodId": "period-registration",
            "shiftName": name,
            "topicIds": list(topics),
            "openTime": opens.isoformat(),
            "closeTime": closes.isoformat(),
        },
    )["id"]
    return shift, opens, closes


def audit(action, target):
    return any(r["target_entity_id"] == target for r in admin.call("GET", "/admin/audit?action=" + action))


def requests(key):
    events = mock.call("GET", "/__admin/requests")["requests"]
    return [e for e in events if e["request"]["headers"].get("Idempotency-Key") == key]


def main():
    admin.login("admin01")
    student.login("24020052")
    assert sql("select status from registration_shifts where shift_id='shift-demo'") == "OPEN", (
        "Fresh QA volume required"
    )
    admin.call("POST", "/admin/shifts/shift-demo/close", expected=202)
    observed("shift-demo", "COMPLETED")
    sql("""INSERT INTO student_period_memberships(membership_id,student_id,period_id,topic_id)
           VALUES ('dung-member','sv01','period-registration','topic-other');
           UPDATE research_topics SET current_approved_students=1 WHERE topic_id='topic-other';
           INSERT INTO topic_registrations(registration_id,topic_id,student_id,period_id,profile_snapshot_json)
           VALUES ('dung-pending','topic-other','sv02','period-registration','{}')""")
    shift, opens, closes = create_shift("Dung BG-03", ["topic-other"])

    def status():
        rows = admin.call("GET", "/periods/current")["registration_shifts"]
        return next(r["status"] for r in rows if r["shift_id"] == shift)

    wait(lambda: status() == "OPEN")
    open_lag = (datetime.now(zone).replace(tzinfo=None) - opens).total_seconds()
    assert audit("SHIFT_OPENED", shift)
    assert any(
        "Ca đăng ký đã mở" in n["title"] and "Dung BG-03" in n["content"] for n in student.call("GET", "/notifications")
    )
    wait(lambda: status() == "CLOSED")
    close_lag = (datetime.now(zone).replace(tzinfo=None) - closes).total_seconds()
    completed = observed(shift, "COMPLETED", 300)
    sync_lag = (datetime.now(zone).replace(tzinfo=None) - closes).total_seconds()
    assert open_lag <= 60 and close_lag <= 60 and sync_lag <= 300 and audit("SHIFT_CLOSED", shift)
    assert sql("select status from research_topics where topic_id='topic-other'") == "IN_PROGRESS"
    assert sql("select status from topic_registrations where registration_id='dung-pending'") == "REJECTED"
    key = completed["idempotency_key"]
    original = requests(key)
    assert len(original) == 1 and "topic-other" in original[0]["request"]["body"]
    record("BG-03", shift=shift, open_delay_s=open_lag, close_delay_s=close_lag, sync_delay_s=sync_lag)
    task = completed["task_id"]
    before = len(admin.call("GET", "/admin/audit?action=SYSTEM_FACULTY_SYNC_RECOVERED"))
    sql(
        f"UPDATE faculty_sync_tasks SET status='IN_PROGRESS',next_retry_at=NOW()-INTERVAL 10 SECOND WHERE task_id='{task}'"
    )
    observed(shift, "COMPLETED")
    replay = requests(key)
    assert len(replay) == 2 and replay[0]["request"]["body"] == replay[1]["request"]["body"]
    assert len(admin.call("GET", "/admin/audit?action=SYSTEM_FACULTY_SYNC_RECOVERED")) > before
    record("RCV-03", task=task, requests=len(replay), identical_key_and_body=True, recovery_audit=True)

    faults()


def faults():
    admin.login("admin01")
    for label, response in [
        ("503", {"status": 503, "headers": {"Retry-After": "3"}}),
        ("429", {"status": 429, "headers": {"Retry-After": "3"}}),
        ("timeout", {"status": 200, "fixedDelayMilliseconds": 5000}),
        ("422", {"status": 422}),
    ]:
        mapping = str(uuid4())
        path = "/__admin/mappings/" + mapping
        mock.call(
            "POST",
            "/__admin/mappings",
            {
                "id": mapping,
                "priority": 1,
                "request": {"method": "POST", "urlPath": "/faculty/sync"},
                "response": response,
            },
            expected=201,
        )
        try:
            shift, _, closes = create_shift("Dung FI-01 " + label)
            state = "FAILED_INTERVENTION_REQUIRED" if label == "422" else "PENDING"
            row = wait(lambda: r if (r := tasks(shift, state)) and r["retry_count"] >= 1 else None, 60)
            elapsed = (datetime.now(zone).replace(tzinfo=None) - closes).total_seconds()
            key = row["idempotency_key"]
            if label == "422":
                wait(lambda: any(row["task_id"] in n["content"] for n in admin.call("GET", "/notifications")))
                assert (datetime.now(zone).replace(tzinfo=None) - closes).total_seconds() <= 60
            mock.call("DELETE", path)
            if label == "422":
                admin.call("POST", "/admin/faculty-sync/" + row["task_id"] + "/retry")
            final = observed(shift, "COMPLETED")
            events = sorted(requests(key), key=lambda e: e["request"]["loggedDate"])
            assert len(events) >= 2 and final["idempotency_key"] == key
            assert len({e["request"]["body"] for e in events}) == 1
            interval = (events[-1]["request"]["loggedDate"] - events[0]["request"]["loggedDate"]) / 1000
            passed = {"503": 2 <= interval < 3, "429": 3 <= interval < 5}.get(label, True)
            if label == "timeout":
                assert elapsed >= 3.5 and interval >= 3.5
            record(
                "FI-01/" + label,
                result="PASS" if passed else "FAIL",
                shift=shift,
                observed=state,
                retry_count=row["retry_count"],
                fault_observed_s=elapsed,
                request_interval_s=interval,
                final=final["status"],
            )
        finally:
            mock.call("DELETE", path, expected=(200, 404))


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--faults-only", action="store_true")
    faults() if parser.parse_args().faults_only else main()
