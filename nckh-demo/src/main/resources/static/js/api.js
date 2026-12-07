import { t } from "./i18n.js";
const base = "/api/v1";
let csrfToken;

export class ApiError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

export async function api(path, { method = "GET", body, key } = {}) {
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
  const response = await fetch(base + path, { method, headers, body, cache: "no-store" });
  const text = await response.text();
  const data = text && response.headers.get("Content-Type")?.includes("json") ? JSON.parse(text) : null;
  if (!response.ok) throw new ApiError(response.status, t(data?.message ?? "Yêu cầu chưa được thực hiện."));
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
