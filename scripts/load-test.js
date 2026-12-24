import http from "k6/http";
import { check, sleep } from "k6";

/**
 * k6 Load Test Script for UET NCKH Portal (100 - 150 CCU SLA Verification)
 *
 * Usage:
 *   k6 run scripts/load-test.js
 *   k6 run -e BASE_URL=http://127.0.0.1:8180 scripts/load-test.js
 *   k6 run -e BASE_URL=http://127.0.0.1:8080 -e TARGET_VUS=150 scripts/load-test.js
 */
const BASE_URL = (__ENV.BASE_URL || "http://127.0.0.1:8180").replace(/\/$/, "");
const TARGET_VUS = Number(__ENV.TARGET_VUS || 120);

export const options = {
  stages: [
    { duration: "15s", target: Math.min(50, TARGET_VUS) },
    { duration: "30s", target: TARGET_VUS },
    { duration: "20s", target: Math.max(150, TARGET_VUS) },
    { duration: "15s", target: 0 }
  ],
  thresholds: {
    http_req_failed: ["rate<0.01"],
    http_req_duration: ["p(95)<500", "p(99)<1200"],
    checks: ["rate>0.99"]
  }
};

export function setup() {
  const csrfRes = http.get(`${BASE_URL}/api/v1/auth/csrf`);
  const csrf = csrfRes.json("token");
  const jar = http.cookieJar();
  const cookies = jar.cookiesForURL(`${BASE_URL}/api/v1/auth/csrf`);
  const xsrf = cookies["XSRF-TOKEN"] ? cookies["XSRF-TOKEN"][0] : csrf;

  const loginRes = http.post(
    `${BASE_URL}/api/v1/auth/login`,
    JSON.stringify({ username: "24020052", password: __ENV.DEMO_PASSWORD || "Demo@123456" }),
    {
      headers: {
        "Content-Type": "application/json",
        "X-CSRF-TOKEN": xsrf
      }
    }
  );
  check(loginRes, { "setup login 200": (r) => r.status === 200 });
  const sessionCookies = http.cookieJar().cookiesForURL(`${BASE_URL}/api/v1/auth/login`);
  return {
    sessionCookie: sessionCookies["NCKH_SESSION"] ? sessionCookies["NCKH_SESSION"][0] : ""
  };
}

export default function (data) {
  // 1. Public topic catalog search & current period lookup
  const topicsRes = http.get(`${BASE_URL}/api/v1/topics?page=0`);
  check(topicsRes, {
    "GET /topics 200": (r) => r.status === 200,
    "GET /topics has items": (r) => Array.isArray(r.json("items"))
  });

  const periodRes = http.get(`${BASE_URL}/api/v1/periods/current`);
  check(periodRes, {
    "GET /periods/current 200": (r) => r.status === 200
  });

  // 2. Authenticated student read workload (profile, registrations, notifications)
  if (data.sessionCookie) {
    const authParams = {
      headers: { Cookie: `NCKH_SESSION=${data.sessionCookie}` }
    };
    const profileRes = http.get(`${BASE_URL}/api/v1/profile`, authParams);
    check(profileRes, { "GET /profile 200": (r) => r.status === 200 });

    const regsRes = http.get(`${BASE_URL}/api/v1/registrations`, authParams);
    check(regsRes, { "GET /registrations 200": (r) => r.status === 200 });

    const notifRes = http.get(`${BASE_URL}/api/v1/notifications`, authParams);
    check(notifRes, { "GET /notifications 200": (r) => r.status === 200 });
  }

  sleep(0.5);
}
