import { t } from "./i18n.js";
const base = "/api/v1";
let csrfToken;

export class ApiError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

function uploadLimitMb(path) {
  if (path === "/profile") return 5;
  if (path === "/error-reports" || path.endsWith("/messages")) return 10;
  return 50;
}

const fileSizeMessage = (limit) => t("Tệp rỗng hoặc vượt quá {limit} MB. Hãy chọn tệp nhỏ hơn.", { limit });

// Giới hạn dung lượng do máy chủ điền sẵn vào câu, nên tách số ra để dịch.
function serverMessage(message) {
  const limit = message?.match(/^Tệp rỗng hoặc vượt quá (\d+) MB\./)?.[1];
  return limit ? fileSizeMessage(limit) : t(message ?? "Yêu cầu chưa được thực hiện.");
}

export async function api(path, { method = "GET", body, key } = {}) {
  if (body instanceof FormData) {
    const file = body.get("file");
    const maxMb = uploadLimitMb(path);
    if (file instanceof File && file.size > maxMb * 1024 * 1024) {
      throw new ApiError(422, fileSizeMessage(maxMb));
    }
  }
  const headers = { Accept: "application/json" };
  if (method !== "GET") {
    if (!csrfToken) csrfToken = (await api("/auth/csrf")).token;
    headers["X-CSRF-TOKEN"] = csrfToken;
  }
  if (key) headers["Idempotency-Key"] = key;
  if (body && !(body instanceof FormData)) {
    headers["Content-Type"] = "application/json";
    body = JSON.stringify(body);
  }
  let response;
  try {
    response = await fetch(base + path, { method, headers, body, cache: "no-store" });
  } catch {
    throw new ApiError(0, t("Không thể kết nối máy chủ hoặc tệp vượt quá giới hạn dung lượng."));
  }
  const text = await response.text();
  const data = text && response.headers.get("Content-Type")?.includes("json") ? JSON.parse(text) : null;
  if (!response.ok) throw new ApiError(response.status, serverMessage(data?.message));
  return data;
}

export function multipart(data, file) {
  const form = new FormData();
  if (data != null) form.append("data", new Blob([JSON.stringify(data)], { type: "application/json" }));
  if (file?.size) form.append("file", file, file.name);
  return form;
}

export function requestMultipart(path, data, file, method = "POST", key = null) {
  return api(path, { method, body: multipart(data, file), key });
}

export function parseJson(value, fallback) {
  try {
    return JSON.parse(value) ?? fallback;
  } catch {
    return fallback;
  }
}

export const get = (path) => api(path);
export const post = (path, body) => api(path, { method: "POST", body });
export const put = (path, body) => api(path, { method: "PUT", body });
export const fileLink = (path) => base + path;
