// Kịch bản tải k6 cho kiểm thử phi chức năng. Chạy qua nfr_test.py, cần dữ liệu từ seed.sql.
// MODE: chuan (NFR 5.2) | giao-dich (NFR 5.3) | suc-chua, dot-bien (NFR 5.1) | tep (NFR 5.2, tệp 50 MB)
import http from "k6/http";
import { check, sleep } from "k6";
import exec from "k6/execution";
import { Counter, Trend } from "k6/metrics";

const BASE = (__ENV.BASE_URL || "http://backend:8080") + "/api/v1";
const MODE = __ENV.MODE || "chuan";
const OUT = __ENV.OUT || "/out";
const THINK_MIN = Number(__ENV.THINK_MIN || 1);
const THINK_MAX = Number(__ENV.THINK_MAX || 3);
const FILE_SIZE = 50 * 1024 * 1024;

const giaoDich = new Counter("giao_dich_ok");
const traCuu = new Counter("tra_cuu_ok");
const taiLen = new Trend("tai_len_50mb", true);
const taiXuong = new Trend("tai_xuong_50mb", true);

const pad = (n, width) => String(n).padStart(width, "0");
const token = (kind, n) => `nfr-${kind}-${pad(n, 5)}-`.padEnd(43, "x");
const student = (n) => `NCKH_SESSION=${token("sv", n)}; XSRF-TOKEN=nfr-csrf`;
const lecturer = (n) => `NCKH_SESSION=${token("gv", n)}; XSRF-TOKEN=nfr-csrf`;
const headers = (cookie, extra) => Object.assign({ Cookie: cookie, "X-CSRF-TOKEN": "nfr-csrf" }, extra || {});
const pick = (list) => list[Math.floor(Math.random() * list.length)];
const think = () => sleep(THINK_MIN + Math.random() * (THINK_MAX - THINK_MIN));

const steps = [100, 200, 300, 400, 500];

const scenarios = {
  // 50 -> 100 làm nóng, sau đó đo trong vùng 100–150 người dùng ảo.
  chuan: {
    lam_nong: { executor: "ramping-vus", exec: "browse", startVUs: 10, gracefulRampDown: "0s", gracefulStop: "0s",
      stages: [{ duration: "10s", target: 50 }, { duration: "15s", target: 100 }] },
    do: { executor: "ramping-vus", exec: "browse", startTime: "25s", startVUs: 100, gracefulRampDown: "5s",
      stages: [{ duration: "20s", target: 150 }, { duration: "40s", target: 150 }] }
  },
  // Mỗi lượt gồm 1 đăng ký và 1 phê duyệt, tức 2 giao dịch.
  "giao-dich": {
    dang_ky: { executor: "constant-arrival-rate", exec: "registerAndApprove", rate: 60, timeUnit: "1m",
      duration: "60s", preAllocatedVUs: 10, maxVUs: 30 },
    tra_cuu: { executor: "constant-arrival-rate", exec: "lookup", rate: 300, timeUnit: "1m",
      duration: "60s", preAllocatedVUs: 15, maxVUs: 40 },
    tham_do: { executor: "constant-arrival-rate", exec: "registerAndApprove", rate: 300, timeUnit: "1m",
      startTime: "65s", duration: "60s", preAllocatedVUs: 20, maxVUs: 60 }
  },
  "suc-chua": Object.fromEntries(steps.map((vus, i) => [`ccu_${vus}`, {
    executor: "constant-vus", exec: "browse", vus, startTime: `${i * 25}s`, duration: "25s", gracefulStop: "0s" }])),
  // Ứng với LT-04 của nhóm, thêm 20 người dùng trước và sau để xem độ trễ có hồi lại không.
  "dot-bien": {
    truoc: { executor: "constant-vus", exec: "browse", vus: 20, duration: "20s", gracefulStop: "0s" },
    dot_bien: { executor: "ramping-vus", exec: "browse", startTime: "20s", startVUs: 20, gracefulRampDown: "0s", gracefulStop: "0s",
      stages: [{ duration: "20s", target: 500 }, { duration: "60s", target: 500 }, { duration: "20s", target: 20 }] },
    sau: { executor: "constant-vus", exec: "browse", startTime: "120s", vus: 20, duration: "25s", gracefulStop: "0s" }
  },
  tep: {
    nen: { executor: "constant-vus", exec: "browse", vus: 100, duration: "90s", gracefulStop: "5s" },
    tep_50mb: { executor: "per-vu-iterations", exec: "files", vus: 2, iterations: 10, startTime: "5s", maxDuration: "85s" }
  }
};

// Ngưỡng lấy từ Đặc tả bổ sung. Biểu thức ">=0" chỉ để k6 ghi số liệu của nhóm đó, không phải tiêu chí.
const show = ["p(95)>=0"];
const thresholds = {
  chuan: {
    "http_req_duration{scenario:do,nhom:danh_sach}": ["p(95)<1500"],
    "http_req_duration{scenario:do,nhom:tim_kiem}": ["p(95)<2000"],
    "http_req_failed{scenario:do}": ["rate>=0"],
    "http_reqs{scenario:do}": ["count>=0"]
  },
  "giao-dich": {
    "giao_dich_ok{scenario:dang_ky}": ["count>=100"],
    "tra_cuu_ok{scenario:tra_cuu}": ["count>=250"],
    "giao_dich_ok{scenario:tham_do}": ["count>=0"],
    "http_req_duration{nhom:dang_ky}": show,
    "http_req_duration{nhom:phe_duyet}": show
  },
  "suc-chua": Object.fromEntries(steps.flatMap((vus) => [
    [`http_req_duration{scenario:ccu_${vus},nhom:danh_sach}`, show],
    [`http_req_duration{scenario:ccu_${vus},nhom:tim_kiem}`, show],
    [`http_req_failed{scenario:ccu_${vus}}`, ["rate>=0"]],
    [`http_reqs{scenario:ccu_${vus}}`, ["count>=0"]]
  ])),
  "dot-bien": Object.fromEntries(["truoc", "dot_bien", "sau"].flatMap((name) => [
    [`http_req_duration{scenario:${name}}`, show], [`http_req_failed{scenario:${name}}`, ["rate>=0"]]])),
  tep: { tai_len_50mb: ["p(95)<10000"], tai_xuong_50mb: ["p(95)<10000"] }
};
// Dừng sớm để không làm treo máy: đây là chốt an toàn, không phải tiêu chí đạt.
thresholds[MODE].http_req_failed = [{ threshold: "rate<0.5", abortOnFail: true, delayAbortEval: "15s" }];

export const options = {
  scenarios: scenarios[MODE],
  thresholds: thresholds[MODE],
  summaryTrendStats: ["avg", "med", "p(95)", "p(99)", "max", "count"],
  systemTags: ["status", "method", "name", "scenario", "error_code"],
  discardResponseBodies: true
};

function get(path, nhom, cookie) {
  const response = http.get(BASE + path, {
    headers: cookie ? headers(cookie) : {},
    tags: { nhom, name: path.split("?")[0] }
  });
  const ok = check(response, { "tra cứu thành công": (r) => r.status === 200 || r.status === 204 });
  if (ok) traCuu.add(1);
}

const AREAS = ["Khoa học dữ liệu", "Trí tuệ nhân tạo", "Kỹ thuật phần mềm", "Internet vạn vật", "Hệ thống thông tin"];
const WORDS = ["mô hình", "dữ liệu", "NFR-1", "tối ưu", "Giảng viên thử 12", ""];

function search(cookie) {
  const query = `q=${encodeURIComponent(pick(WORDS))}&area=${encodeURIComponent(pick(AREAS))}`
    + `&period=nfr-period&status=${pick(["", "APPROVED"])}&page=${Math.floor(Math.random() * 3)}`;
  get(`/topics?${query}`, "tim_kiem", cookie);
}

const STUDENT_LISTS = ["/topics?page=0", "/registrations", "/notifications", "/reports", "/appointments"];
const LECTURER_LISTS = ["/topics/supervision", "/registrations/applicants", "/reports/tracking", "/notifications"];

// Mỗi người dùng ảo giữ phiên riêng: 9 sinh viên thì có 1 giảng viên, cứ 3 lượt xem thì có 1 lượt lọc.
export function browse() {
  const user = ((exec.vu.idInTest - 1) % 500) + 1;
  const isLecturer = user % 10 === 0;
  const cookie = isLecturer ? lecturer(user) : student(5000 + user);
  if (Math.random() < 0.3) search(cookie);
  else get(pick(isLecturer ? LECTURER_LISTS : STUDENT_LISTS), "danh_sach", cookie);
  think();
}

export function lookup() {
  const cookie = student(5001 + (exec.scenario.iterationInTest % 500));
  if (Math.random() < 0.3) search(cookie);
  else get(pick(STUDENT_LISTS), "danh_sach", cookie);
}

// Đề tài 1–200, mỗi đề tài 5 chỗ. Hai pha dùng hai dải sinh viên và hai dải đề tài khác nhau.
export function registerAndApprove() {
  const probing = exec.scenario.name === "tham_do";
  const i = exec.scenario.iterationInTest;
  const topic = probing ? 51 + (i % 150) : 1 + (i % 50);
  const sv = (probing ? 501 : 1) + i;
  const registered = http.post(`${BASE}/registrations/topics/nfr-topic-${pad(topic, 3)}`, "{}", {
    headers: headers(student(sv), { "Content-Type": "application/json", "Idempotency-Key": `nfr-${sv}` }),
    responseType: "text",
    tags: { nhom: "dang_ky", name: "/registrations/topics/{id}" }
  });
  if (!check(registered, { "đăng ký 201": (r) => r.status === 201 })) return;
  giaoDich.add(1);
  const id = registered.json("registrationId");
  const approved = http.post(`${BASE}/registrations/${id}/approve`, "{}", {
    headers: headers(lecturer(topic), { "Content-Type": "application/json" }),
    tags: { nhom: "phe_duyet", name: "/registrations/{id}/approve" }
  });
  if (check(approved, { "phê duyệt 200": (r) => r.status === 200 })) giaoDich.add(1);
}

let pdf = null;

export function files() {
  if (!pdf) {
    const bytes = new Uint8Array(FILE_SIZE);
    [0x25, 0x50, 0x44, 0x46, 0x2d, 0x31, 0x2e, 0x34, 0x0a].forEach((b, i) => { bytes[i] = b; });
    pdf = bytes.buffer;
  }
  const n = 1 + (exec.vu.idInTest % 10);
  const cookie = student(9950 + n);
  const uploaded = http.post(`${BASE}/reports/topics/nfr-exec-${pad(n, 2)}`, {
    data: http.file(JSON.stringify({ reportType: "PERIODIC", phaseNumber: 1, note: "nfr" }), "data.json", "application/json"),
    file: http.file(pdf, "bao-cao.pdf", "application/pdf")
  }, { headers: headers(cookie), responseType: "text", timeout: "60s", tags: { nhom: "tai_len", name: "/reports/topics/{id}" } });
  if (!check(uploaded, { "tải lên 201": (r) => r.status === 201 })) return;
  taiLen.add(uploaded.timings.duration);

  const id = uploaded.json("id");
  const listed = http.get(`${BASE}/reports`, {
    headers: headers(cookie), responseType: "text", tags: { nhom: "phu", name: "/reports" } });
  const report = listed.json().find((row) => row.report_id === id);
  const downloaded = http.get(`${BASE}/reports/${id}/files/${report.attachment_file_id}`, {
    headers: headers(cookie), timeout: "60s", tags: { nhom: "tai_xuong", name: "/reports/{id}/files/{file}" } });
  if (check(downloaded, { "tải xuống đủ 50 MB": (r) => r.status === 200 && Number(r.headers["Content-Length"]) === FILE_SIZE }))
    taiXuong.add(downloaded.timings.duration);
}

export function handleSummary(data) {
  const lines = Object.entries(data.metrics)
    .filter(([name]) => name.includes("{") || /^(giao_dich|tra_cuu|tai_)/.test(name))
    .map(([name, metric]) => `${name}: ${JSON.stringify(metric.values)}`);
  return { stdout: lines.join("\n") + "\n", [`${OUT}/k6-${MODE}.json`]: JSON.stringify(data, null, 2) };
}
