import http from "k6/http";
import { check, group, sleep } from "k6";
import { Trend, Counter, Rate } from "k6/metrics";

/**
 * Kịch bản kiểm tải NFR cho Hệ thống Quản lý Sinh viên NCKH (UET - Nhóm 1)
 * Hỗ trợ các PROFILE: smoke | standard_150 | peak_500 | spike_500 | upload_50mb
 */
const BASE_URL = (__ENV.BASE_URL || "http://127.0.0.1:8080").replace(/\/$/, "");
const PASSWORD = __ENV.DEMO_PASSWORD || "Demo@123456";
const PROFILE = __ENV.PROFILE || "standard_150";
const UPLOAD_MB = Number(__ENV.UPLOAD_MB || 5); // Đặt 5 (CV) hoặc 50 (Báo cáo)

// Custom metrics ánh xạ trực tiếp sang SLA Mục 5.2 & 5.3 Supplementary Spec
const listDuration = new Trend("nckh_list_duration", true);        // SLA: P95 < 1500ms
const searchDuration = new Trend("nckh_search_duration", true);    // SLA: P95 < 2000ms
const authReadDuration = new Trend("nckh_auth_read_duration", true);
const uploadDuration = new Trend("nckh_upload_duration", true);    // SLA: P95 < 10000ms
const searchRequests = new Counter("nckh_search_requests");
const bizTxRequests = new Counter("nckh_biz_tx_requests");
const appErrorRate = new Rate("nckh_error_rate");

const PROFILES = {
  smoke: {
    stages: [{ duration: "30s", target: 10 }],
    thresholds: {
      http_req_failed: ["rate<0.01"],
      nckh_list_duration: ["p(95)<1500"],
      nckh_search_duration: ["p(95)<2000"],
      checks: ["rate>0.99"]
    }
  },
  standard_150: {
    stages: [
      { duration: "20s", target: 50 },
      { duration: "50s", target: 120 },
      { duration: "60s", target: 150 },
      { duration: "30s", target: 100 },
      { duration: "20s", target: 0 }
    ],
    thresholds: {
      http_req_failed: ["rate<0.01"],
      nckh_error_rate: ["rate<0.01"],
      nckh_list_duration: ["p(95)<1500"],
      nckh_search_duration: ["p(95)<2000"],
      checks: ["rate>0.99"]
    }
  },
  peak_500: {
    stages: [
      { duration: "30s", target: 150 },
      { duration: "45s", target: 350 },
      { duration: "90s", target: 500 },
      { duration: "45s", target: 250 },
      { duration: "30s", target: 0 }
    ],
    thresholds: {
      http_req_failed: ["rate<0.02"],
      nckh_list_duration: ["p(95)<3000"],
      nckh_search_duration: ["p(95)<4000"],
      checks: ["rate>0.98"]
    }
  },
  spike_500: {
    stages: [
      { duration: "15s", target: 20 },
      { duration: "20s", target: 500 },
      { duration: "60s", target: 500 },
      { duration: "25s", target: 20 },
      { duration: "15s", target: 0 }
    ],
    thresholds: {
      http_req_failed: ["rate<0.03"],
      checks: ["rate>0.97"]
    }
  },
  upload_50mb: {
    stages: [
      { duration: "15s", target: 5 },
      { duration: "45s", target: 10 },
      { duration: "15s", target: 0 }
    ],
    thresholds: {
      http_req_failed: ["rate<0.02"],
      nckh_upload_duration: ["p(95)<10000"],
      checks: ["rate>0.98"]
    }
  }
};

export const options = {
  ...(PROFILES[PROFILE] || PROFILES.standard_150),
  insecureSkipTLSVerify: true,
  summaryTrendStats: ["avg", "min", "med", "p(90)", "p(95)", "p(99)", "max"]
};

const STUDENTS = ["24020052", "24020196", "24020214", "24020097", "24020025"];
const KEYWORDS = ["LLM", "AI", "tối ưu", "mô hình", "hệ thống", "dữ liệu"];

// Tạo đệm PDF hợp lệ (%PDF-1.4 header) để vượt kiểm tra magic bytes khi đo upload
function makeDummyPdfBytes(sizeMb) {
  const header = "%PDF-1.4\n%NCKH-LOAD-TEST\n";
  const targetLen = Math.max(1024, Math.floor(sizeMb * 1024 * 1024));
  const chunk = "0123456789ABCDEF".repeat(64); // 1 KB
  let body = header;
  while (body.length < targetLen) {
    body += chunk;
  }
  return body.slice(0, targetLen);
}

const PDF_PAYLOAD = PROFILE === "upload_50mb" ? makeDummyPdfBytes(UPLOAD_MB) : null;

function loginAccount(username) {
  const jar = new http.CookieJar();
  const csrfRes = http.get(`${BASE_URL}/api/v1/auth/csrf`, { jar });
  const csrfToken = csrfRes.status === 200 ? csrfRes.json("token") : "";
  const cookies = jar.cookiesForURL(`${BASE_URL}/api/v1/auth/csrf`);
  const xsrf = cookies["XSRF-TOKEN"] ? cookies["XSRF-TOKEN"][0] : csrfToken;

  const loginRes = http.post(
    `${BASE_URL}/api/v1/auth/login`,
    JSON.stringify({ username, password: PASSWORD }),
    {
      jar,
      headers: {
        "Content-Type": "application/json",
        "X-CSRF-TOKEN": xsrf
      }
    }
  );
  const ok = check(loginRes, { [`setup login ${username} 200`]: (r) => r.status === 200 });
  const sessionCookies = jar.cookiesForURL(`${BASE_URL}/api/v1/auth/login`);
  const session = sessionCookies["NCKH_SESSION"] ? sessionCookies["NCKH_SESSION"][0] : "";
  const xsrfAfter = sessionCookies["XSRF-TOKEN"] ? sessionCookies["XSRF-TOKEN"][0] : xsrf;
  return ok ? { username, session, xsrf: xsrfAfter } : null;
}

export function setup() {
  const sessions = [];
  for (const u of STUDENTS) {
    const s = loginAccount(u);
    if (s && s.session) sessions.push(s);
  }
  // Lấy 01 topicId công khai để phục vụ kiểm thử xem chi tiết & giao dịch
  const tRes = http.get(`${BASE_URL}/api/v1/topics?page=0`);
  let sampleTopicId = "";
  if (tRes.status === 200) {
    const items = tRes.json("items") || [];
    if (items.length > 0) sampleTopicId = items[0].topic_id || items[0].topicId || items[0].id || "";
  }
  return { sessions, sampleTopicId };
}

export default function (data) {
  const sess = data.sessions.length > 0 ? data.sessions[(__VU - 1) % data.sessions.length] : null;
  const authHeaders = sess ? { Cookie: `NCKH_SESSION=${sess.session}; XSRF-TOKEN=${sess.xsrf}`, "X-CSRF-TOKEN": sess.xsrf } : {};

  if (PROFILE === "upload_50mb") {
    if (!sess) return;
    const formData = {
      data: http.file(
        JSON.stringify({
          phoneNumber: "0912345678",
          skills: ["Java", "k6"],
          experiences: "Load test",
          researchInterests: ["Software Engineering"]
        }),
        "data.json",
        "application/json"
      ),
      file: http.file(PDF_PAYLOAD, `cv_vu${__VU}_${__ITER}.pdf`, "application/pdf")
    };
    const upRes = http.put(`${BASE_URL}/api/v1/profile`, formData, { headers: authHeaders, timeout: "30s" });
    uploadDuration.add(upRes.timings.duration);
    bizTxRequests.add(1);
    const ok = check(upRes, { "PUT /profile multipart 200": (r) => r.status === 200 });
    appErrorRate.add(!ok);
    sleep(1);
    return;
  }

  // Nhóm 1: Xem danh sách đề tài & đợt NCKH hiện hành (SLA P95 < 1.5s)
  group("list_and_period", () => {
    const r1 = http.get(`${BASE_URL}/api/v1/topics?page=0`, { tags: { op: "list_topics" } });
    listDuration.add(r1.timings.duration);
    searchRequests.add(1);
    const ok1 = check(r1, { "GET /topics 200": (r) => r.status === 200 });
    appErrorRate.add(!ok1);

    const r2 = http.get(`${BASE_URL}/api/v1/periods/current`, { tags: { op: "current_period" } });
    listDuration.add(r2.timings.duration);
    const ok2 = check(r2, { "GET /periods/current 200": (r) => r.status === 200 });
    appErrorRate.add(!ok2);
  });

  // Nhóm 2: Tìm kiếm & lọc đa tiêu chí (SLA P95 < 2.0s)
  group("multi_criteria_search", () => {
    const kw = encodeURIComponent(KEYWORDS[(__VU + __ITER) % KEYWORDS.length]);
    const rSearch = http.get(`${BASE_URL}/api/v1/topics?keyword=${kw}&status=APPROVED&page=0`, {
      tags: { op: "search_topics" }
    });
    searchDuration.add(rSearch.timings.duration);
    searchRequests.add(1);
    const okS = check(rSearch, { "GET /topics?keyword 200": (r) => r.status === 200 });
    appErrorRate.add(!okS);

    if (data.sampleTopicId) {
      const rDet = http.get(`${BASE_URL}/api/v1/topics/${data.sampleTopicId}`, { tags: { op: "topic_detail" } });
      listDuration.add(rDet.timings.duration);
      searchRequests.add(1);
      const okD = check(rDet, { "GET /topics/{id} 200": (r) => r.status === 200 });
      appErrorRate.add(!okD);
    }
  });

  // Nhóm 3: Khối lượng công việc sau đăng nhập (Hồ sơ, Đăng ký, Thông báo, Kiểm tra điều kiện đăng ký)
  if (sess) {
    group("authenticated_student_flow", () => {
      const p = { headers: authHeaders, tags: { op: "auth_read" } };
      const rProf = http.get(`${BASE_URL}/api/v1/profile`, p);
      authReadDuration.add(rProf.timings.duration);
      const okP = check(rProf, { "GET /profile 200": (r) => r.status === 200 });
      appErrorRate.add(!okP);

      const rReg = http.get(`${BASE_URL}/api/v1/registrations`, p);
      listDuration.add(rReg.timings.duration);
      const okR = check(rReg, { "GET /registrations 200": (r) => r.status === 200 });
      appErrorRate.add(!okR);

      const rNoti = http.get(`${BASE_URL}/api/v1/notifications`, p);
      listDuration.add(rNoti.timings.duration);
      const okN = check(rNoti, { "GET /notifications 200": (r) => r.status === 200 });
      appErrorRate.add(!okN);

      if (data.sampleTopicId) {
        const rElig = http.get(`${BASE_URL}/api/v1/registrations/topics/${data.sampleTopicId}/eligibility`, p);
        bizTxRequests.add(1);
        const okE = check(rElig, { "GET /registrations/eligibility 200": (r) => r.status === 200 });
        appErrorRate.add(!okE);
      }
    });
  }

  sleep(0.5);
}
