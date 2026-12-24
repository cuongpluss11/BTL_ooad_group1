"""BG-05, FI-05, RCV-05 DB (Tạ Duy Anh): kiểm thử NFR trên stack QA sạch nckh-qa-duyanh.

python -X utf8 scripts/check-nfr-duyanh.py --project nckh-qa-duyanh --port 8185 --mailpit 8125 --out docs/kiem-thu/evidence/member-duyanh
"""

import argparse
import json
import runpy
import subprocess
import sys
import time
from datetime import datetime, timedelta
from pathlib import Path

demo = runpy.run_path(str(Path(__file__).with_name("check-demo.py")))
Client = demo["Client"]
wait_for = demo["wait_for"]


def mysql(project, sql, allowed=0):
    return demo["mysql"](project, sql, allowed=allowed)


def run_bg05(project, base_url, mailpit_port):
    api = base_url + "/api/v1"
    target_user = "24020214"  # sv03
    client = Client(api)
    # Reset clean attempt state for repeatable execution
    mysql(
        project,
        f"UPDATE accounts SET failed_login_attempts=0, failed_window_start=NULL, locked_until=NULL WHERE username='{target_user}'",
    )

    # 1. Trigger 5 failed logins -> 30-min lockout
    statuses = []
    for _ in range(5):
        statuses.append(client.login(target_user, password="WrongPassword!123", expected=401))

    row_locked = (
        mysql(
            project,
            f"SELECT account_id, failed_login_attempts, locked_until, TIMESTAMPDIFF(MINUTE, NOW(), locked_until) FROM accounts WHERE username='{target_user}'",
        )
        .strip()
        .split("\t")
    )
    assert int(row_locked[1]) == 5 and int(row_locked[3]) >= 28, row_locked

    # Verify correct password is still blocked (401) during 30-min lock
    Client(api).login(target_user, password=demo["DEMO_PASSWORD"], expected=401)

    # 2. Time-travel locked_until past expiry -> valid password succeeds 200 and resets counter
    mysql(project, f"UPDATE accounts SET locked_until = NOW() - INTERVAL 5 SECOND WHERE username='{target_user}'")
    sv_ok = Client(api)
    me = sv_ok.login(target_user, password=demo["DEMO_PASSWORD"], expected=200)
    row_recovered = (
        mysql(
            project,
            f"SELECT failed_login_attempts, locked_until FROM accounts WHERE username='{target_user}'",
        )
        .strip()
        .split("\t")
    )
    assert int(row_recovered[0]) == 0 and row_recovered[1] == "NULL", row_recovered

    # 3. Guarantee & inspect background SYSTEM audit_logs (actor_id IS NULL) + USER audit_logs
    dean = Client(api)
    dean.login("dean01")
    prev_period_cfg = mysql(
        project, "SELECT config_value FROM system_configs WHERE config_key='current_research_period'"
    ).strip()
    now = datetime.now(demo["VIETNAM"]).replace(microsecond=0, tzinfo=None)
    # Publish a temporary period with proposalStart already due so JobPollingScheduler runs as SYSTEM (actor_id IS NULL)
    period = dean.call(
        "POST",
        "/periods",
        {
            "name": "Đợt kiểm thử BG-05",
            "academicYear": "2026–2027",
            "proposalStart": (now - timedelta(seconds=2)).isoformat(),
            "proposalEnd": (now + timedelta(minutes=5)).isoformat(),
            "approvalEnd": (now + timedelta(minutes=10)).isoformat(),
            "registrationStart": (now + timedelta(minutes=15)).isoformat(),
            "registrationEnd": (now + timedelta(minutes=20)).isoformat(),
            "reportDeadline": (now + timedelta(minutes=25)).isoformat(),
            "defenseDate": (now + timedelta(minutes=30)).isoformat(),
            "resultPublishDate": (now + timedelta(minutes=35)).isoformat(),
        },
        expected=201,
    )
    period_id = period["id"]
    try:
        wait_for(
            lambda: (
                mysql(
                    project,
                    f"SELECT COUNT(*) FROM audit_logs WHERE actor_id IS NULL AND actor_type='SYSTEM' AND action_name='PERIOD_PHASE_CHANGED' AND target_entity_id='{period_id}'",
                ).strip()
                == "1"
            ),
            timeout=20,
        )
    finally:
        if prev_period_cfg:
            mysql(
                project,
                f"UPDATE system_configs SET config_value='{prev_period_cfg}' WHERE config_key='current_research_period'",
            )

    sys_logs = mysql(
        project,
        f"SELECT log_id, actor_type, actor_id, action_name, target_entity_name, outcome, timestamp FROM audit_logs WHERE actor_id IS NULL AND actor_type='SYSTEM' AND target_entity_id='{period_id}'",
    ).strip()
    user_logs = (
        mysql(
            project,
            f"SELECT action_name, outcome, client_ip_address, new_data_value FROM audit_logs WHERE actor_id='{row_locked[0]}' ORDER BY timestamp DESC LIMIT 8",
        )
        .strip()
        .splitlines()
    )

    mail_data = Client(f"http://127.0.0.1:{mailpit_port}", csrf_required=False).call("GET", "/api/v1/messages")
    lock_alerts = [
        m.get("Subject", "") for m in mail_data.get("messages", []) if "Cảnh báo đăng nhập" in m.get("Subject", "")
    ]

    return {
        "target_username": target_user,
        "five_wrong_attempts_http": [401] * 5,
        "locked_state": {
            "account_id": row_locked[0],
            "attempts": int(row_locked[1]),
            "locked_until": row_locked[2],
            "minutes_remaining": int(row_locked[3]),
        },
        "valid_password_while_locked_http": 401,
        "login_after_expiry_http": 200,
        "login_after_expiry_account": me["username"],
        "attempts_reset_to": int(row_recovered[0]),
        "background_system_audit_row": sys_logs,
        "user_audit_rows_sample": user_logs,
        "mailpit_lockout_alerts": len(lock_alerts),
    }


def run_fi05(project, base_url):
    api = base_url + "/api/v1"

    # 1. Trigger immutability SQLSTATE 45000 on UPDATE & DELETE
    update_err = mysql(project, "UPDATE audit_logs SET action_name='HACK' LIMIT 1", allowed=1).strip()
    delete_err = mysql(project, "DELETE FROM audit_logs LIMIT 1", allowed=1).strip()
    assert "45000" in update_err or "append-only" in update_err.lower(), update_err
    assert "45000" in delete_err or "append-only" in delete_err.lower(), delete_err

    # 2. Repeated RBAC 403 violations & REQUIRES_NEW persistence + Admin alert <= 60s
    admin = Client(api)
    admin.login("admin01")
    sv = Client(api)
    sv.login("24020052")
    gv = Client(api)
    gv.login("gv01")

    audit_before = int(
        mysql(
            project, "SELECT COUNT(*) FROM audit_logs WHERE action_name IN ('ACCESS_DENIED','OBJECT_ACCESS_DENIED')"
        ).strip()
    )
    alerts_before = len(
        [n for n in admin.call("GET", "/notifications") if "Cảnh báo truy cập bị từ chối" in n.get("title", "")]
    )

    probes = []
    t0 = time.monotonic()
    # Admin cannot view grades (UC 3.9)
    admin.call("GET", "/evaluations/topics/topic-appeal/result", expected=403)
    probes.append({"actor": "admin01", "endpoint": "GET /evaluations/topics/topic-appeal/result", "http": 403})
    admin.call("GET", "/evaluations/results", expected=403)
    probes.append({"actor": "admin01", "endpoint": "GET /evaluations/results", "http": 403})

    # Student cannot access admin audit or approve topics
    sv.call("GET", "/admin/audit", expected=403)
    probes.append({"actor": "24020052", "endpoint": "GET /admin/audit", "http": 403})
    sv.call("POST", "/evaluations/topics/topic-pending/approve", expected=403)
    probes.append({"actor": "24020052", "endpoint": "POST /evaluations/topics/topic-pending/approve", "http": 403})

    # Lecturer cannot self-approve own topic
    gv.call("POST", "/evaluations/topics/topic-pending/approve", expected=403)
    probes.append({"actor": "gv01", "endpoint": "POST /evaluations/topics/topic-pending/approve", "http": 403})

    # Wait for async/REQUIRES_NEW Admin alert
    def got_alert():
        notifs = [
            n for n in admin.call("GET", "/notifications") if "Cảnh báo truy cập bị từ chối" in n.get("title", "")
        ]
        return notifs if len(notifs) > alerts_before else None

    notifs = wait_for(got_alert, timeout=15)
    alert_delay = round(time.monotonic() - t0, 2)

    audit_after = int(
        mysql(
            project, "SELECT COUNT(*) FROM audit_logs WHERE action_name IN ('ACCESS_DENIED','OBJECT_ACCESS_DENIED')"
        ).strip()
    )
    assert audit_after - audit_before >= 5, (audit_before, audit_after)

    # 3. Verify GET /api/v1/admin/audit masks scores/comments
    scored_logs = admin.call("GET", "/admin/audit?action=DEFENSE_SCORED&size=20")
    assert len(scored_logs) > 0, "Expected DEFENSE_SCORED audit logs"
    all_masked = all(
        (row.get("new_data_value") or {}).get("score") == "[MASKED]"
        and (row.get("new_data_value") or {}).get("comment", "[MASKED]") == "[MASKED]"
        for row in scored_logs
    )
    assert all_masked, scored_logs

    return {
        "mysql_update_error": update_err,
        "mysql_delete_error": delete_err,
        "rbac_probes": probes,
        "audit_denied_delta": audit_after - audit_before,
        "admin_alert_delay_seconds": alert_delay,
        "admin_alert_count": len(notifs),
        "defense_scored_logs_checked": len(scored_logs),
        "all_scores_masked": all_masked,
        "sample_masked_audit_entry": scored_logs[0],
    }


def run_rcv05_db(project):
    t_dump = time.monotonic()
    dump = subprocess.run(
        [
            "docker",
            "compose",
            "-p",
            project,
            "exec",
            "-T",
            "mysql",
            "sh",
            "-c",
            'MYSQL_PWD="$MYSQL_PASSWORD" exec mysqldump --single-transaction --no-tablespaces -u nckh nckh_db',
        ],
        capture_output=True,
        timeout=60,
    )
    assert dump.returncode == 0, dump.stderr.decode("utf-8", errors="replace")
    dump_seconds = round(time.monotonic() - t_dump, 3)

    t_restore = time.monotonic()
    restore = subprocess.run(
        [
            "docker",
            "compose",
            "-p",
            project,
            "exec",
            "-T",
            "mysql",
            "sh",
            "-c",
            'MYSQL_PWD="$MYSQL_PASSWORD" exec mysql -u nckh nckh_db',
        ],
        input=dump.stdout,
        capture_output=True,
        timeout=120,
    )
    assert restore.returncode == 0, restore.stderr.decode("utf-8", errors="replace")
    rto_seconds = round(time.monotonic() - t_restore, 3)

    inv1 = int(
        mysql(
            project,
            """
            SELECT COUNT(*) FROM research_topics t
            LEFT JOIN (SELECT topic_id, COUNT(*) cnt FROM student_period_memberships WHERE is_active GROUP BY topic_id) m USING(topic_id)
            WHERE t.current_approved_students > t.max_quota OR t.current_approved_students <> COALESCE(m.cnt, 0)
            """,
        ).strip()
    )
    inv2 = int(
        mysql(
            project,
            """
            SELECT COUNT(*) FROM (
              SELECT student_id, period_id, COUNT(*) c
              FROM student_period_memberships
              WHERE is_active
              GROUP BY student_id, period_id
              HAVING c > 1
            ) dup
            """,
        ).strip()
    )
    inv3 = int(
        mysql(
            project,
            """
            SELECT COUNT(*) FROM research_topics t
            JOIN (
              SELECT topic_id, ROUND(AVG(score), 2) avg_s
              FROM evaluation_records
              WHERE evaluation_round='INITIAL_DEFENSE' AND is_finalized
              GROUP BY topic_id
            ) e USING(topic_id)
            WHERE t.final_defense_score IS NOT NULL AND ABS(t.final_defense_score - e.avg_s) > 0.01
            """,
        ).strip()
    )
    triggers = mysql(project, "SHOW TRIGGERS LIKE 'audit_logs'").strip().splitlines()
    assert inv1 == 0 and inv2 == 0 and inv3 == 0 and len(triggers) == 2, (inv1, inv2, inv3, triggers)

    return {
        "mysqldump_bytes": len(dump.stdout),
        "mysqldump_seconds": dump_seconds,
        "restore_rto_seconds": rto_seconds,
        "invariant_1_quota_mismatch_count": inv1,
        "invariant_2_duplicate_membership_count": inv2,
        "invariant_3_score_mismatch_count": inv3,
        "audit_triggers_intact": len(triggers),
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--project", default="nckh-qa-duyanh")
    parser.add_argument("--port", default="8185")
    parser.add_argument("--mailpit", default="8125")
    parser.add_argument("--out", default="docs/kiem-thu/evidence/member-duyanh")
    parser.add_argument("--only", choices=["bg05", "fi05", "rcv05", "all"], default="all")
    args = parser.parse_args()

    base_url = f"http://127.0.0.1:{args.port}"
    out_dir = Path(args.out)
    out_dir.mkdir(parents=True, exist_ok=True)
    result = {}

    if args.only in ("bg05", "all"):
        print("==> Running BG-05...", flush=True)
        result["BG-05"] = run_bg05(args.project, base_url, args.mailpit)
        print("PASS BG-05", flush=True)

    if args.only in ("fi05", "all"):
        print("==> Running FI-05...", flush=True)
        result["FI-05"] = run_fi05(args.project, base_url)
        print("PASS FI-05", flush=True)

    if args.only in ("rcv05", "all"):
        print("==> Running RCV-05 DB integrity...", flush=True)
        result["RCV-05-DB"] = run_rcv05_db(args.project)
        print("PASS RCV-05-DB", flush=True)

    (out_dir / "nfr-raw.json").write_text(json.dumps(result, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(result, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    main()
