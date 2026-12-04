import { API_ROUTES } from "@/lib/api/routes";
import type { ApiResponse } from "@/types";

/**
 * Lớp HTTP dùng chung cho toàn bộ Frontend.
 *
 * - Base URL lấy từ `VITE_API_BASE_URL`, mặc định trỏ tới Spring Boot ở
 *   `http://localhost:8080/api/v1`.
 * - Tự động gắn `Authorization: Bearer <token>` nếu đã đăng nhập.
 * - Bóc tách `ApiResponse<T>.data` và đọc `ApiResponse.message` khi có lỗi.
 */
export const API_BASE_URL = (
  import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080/api/v1"
).replace(/\/+$/, "");

/** Giữ tương thích với các import cũ (`API_BASE`). */
export const API_BASE = API_BASE_URL;

const ACCESS_TOKEN_KEY = "vju_access_token";
const UNSAFE_METHODS = new Set(["POST", "PUT", "PATCH", "DELETE"]);

export function getAccessToken(): string | null {
  if (typeof window === "undefined") return null;
  try {
    return window.localStorage.getItem(ACCESS_TOKEN_KEY);
  } catch {
    return null;
  }
}

export function setAccessToken(token: string | null): void {
  if (typeof window === "undefined") return;
  try {
    if (token) window.localStorage.setItem(ACCESS_TOKEN_KEY, token);
    else window.localStorage.removeItem(ACCESS_TOKEN_KEY);
  } catch {
    // Trình duyệt chặn storage (chế độ riêng tư) — token chỉ không được lưu lại.
  }
}

export class ApiError extends Error {
  status: number;
  code?: string;
  /** Dữ liệu gốc của response (nếu backend trả kèm). */
  data?: unknown;

  constructor(message: string, status: number, code?: string, data?: unknown) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.code = code;
    this.data = data;
  }
}

type JsonRecord = Record<string, unknown>;

function asRecord(value: unknown): JsonRecord | null {
  return value !== null && typeof value === "object" && !Array.isArray(value)
    ? (value as JsonRecord)
    : null;
}

function pickString(...values: unknown[]): string | undefined {
  for (const value of values) {
    if (typeof value === "string" && value.trim()) return value.trim();
    if (typeof value === "number") return String(value);
  }
  return undefined;
}

/** Đọc message lỗi từ ApiResponse / RFC 7807 / body dạng chuỗi. */
function extractErrorMessage(body: unknown, fallback: string): string {
  const record = asRecord(body);
  if (!record) {
    return typeof body === "string" && body.trim() ? body.trim() : fallback;
  }

  const nested = asRecord(record.data) ?? asRecord(record.error);
  return (
    pickString(
      record.message,
      typeof record.detail === "string" ? record.detail : undefined,
      typeof record.error === "string" ? record.error : undefined,
      record.title,
      nested?.message,
      nested?.detail,
      nested?.title,
    ) ?? fallback
  );
}

function extractErrorCode(body: unknown): string | undefined {
  const record = asRecord(body);
  if (!record) return undefined;
  const nested = asRecord(record.data) ?? asRecord(record.error);
  return pickString(record.code, record.errorCode, nested?.code, nested?.errorCode);
}

function isApiEnvelope(body: unknown): body is ApiResponse<unknown> & JsonRecord {
  const record = asRecord(body);
  if (!record) return false;
  // Backend Spring trả `{ success, message, data }`. Một số endpoint cũ trả
  // `{ code, message, data }`; chỉ coi là envelope khi thật sự có `data`.
  return (
    "success" in record ||
    ("data" in record && ("code" in record || "message" in record))
  );
}

function unwrapApiResponse<T>(body: unknown, status: number): T {
  if (!isApiEnvelope(body)) return body as T;

  const envelope = body as ApiResponse<T> & JsonRecord;
  const numericCode =
    typeof envelope.code === "number"
      ? envelope.code
      : typeof envelope.code === "string" && /^\d+$/.test(envelope.code)
        ? Number(envelope.code)
        : undefined;
  const code = typeof envelope.code === "string" ? envelope.code : undefined;
  const failed =
    envelope.success === false || (numericCode !== undefined && numericCode >= 400);

  if (failed) {
    const message = extractErrorMessage(body, `Request failed (${status})`);
    throw new ApiError(message, numericCode ?? status, code, envelope.data);
  }

  return ("data" in envelope ? envelope.data : envelope) as T;
}

async function parseApiError(response: Response): Promise<ApiError> {
  const fallback = `Request failed (${response.status})`;
  let body: unknown = undefined;

  try {
    const text = await response.text();
    if (text) {
      try {
        body = JSON.parse(text);
      } catch {
        body = text;
      }
    }
  } catch {
    // Không đọc được body — dùng thông báo mặc định.
  }

  return new ApiError(
    extractErrorMessage(body, fallback),
    response.status,
    extractErrorCode(body),
    asRecord(body)?.data,
  );
}

function readCsrfCookie(): string | null {
  if (typeof document === "undefined") return null;
  const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
  return match?.[1] ? decodeURIComponent(match[1]) : null;
}

async function ensureCsrfToken(): Promise<string | null> {
  const existing = readCsrfCookie();
  if (existing) return existing;
  try {
    await fetch(`${API_BASE_URL}${API_ROUTES.auth.csrf}`, {
      credentials: "include",
      headers: { Accept: "application/json" },
    });
  } catch {
    // Backend không dùng CSRF (ví dụ Spring Boot thuần Bearer token).
  }
  return readCsrfCookie();
}

function buildHeaders(init: RequestInit, accessToken: string | null, csrf: string | null) {
  const headers: Record<string, string> = {
    Accept: "application/json",
    ...((init.headers as Record<string, string> | undefined) ?? {}),
  };

  if (accessToken) headers.Authorization = `Bearer ${accessToken}`;
  if (csrf) headers["X-XSRF-TOKEN"] = csrf;

  const hasBody = init.body !== undefined && init.body !== null;
  const isFormData = typeof FormData !== "undefined" && init.body instanceof FormData;
  if (hasBody && !isFormData && !headers["Content-Type"]) {
    headers["Content-Type"] = "application/json";
  }
  return headers;
}

async function sendRequest(
  path: string,
  init: RequestInit = {},
  retried = false,
): Promise<Response> {
  const method = (init.method || "GET").toUpperCase();
  const accessToken = getAccessToken();
  const csrf =
    UNSAFE_METHODS.has(method) && !accessToken ? await ensureCsrfToken() : null;

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...init,
    headers: buildHeaders(init, accessToken, csrf),
    credentials: "include",
  });

  if (response.status === 403 && UNSAFE_METHODS.has(method) && !retried) {
    const err = await parseApiError(response.clone());
    if (err.code === "CSRF_INVALID" || /csrf/i.test(err.message)) {
      await fetch(`${API_BASE_URL}${API_ROUTES.auth.csrf}`, {
        credentials: "include",
      }).catch(() => undefined);
      return sendRequest(path, init, true);
    }
    throw err;
  }

  if (!response.ok) throw await parseApiError(response);
  return response;
}

export async function api<T>(path: string, options: RequestInit = {}): Promise<T> {
  const response = await sendRequest(path, options);
  if (response.status === 204) return undefined as T;

  const text = await response.text();
  if (!text) return undefined as T;

  let body: unknown;
  try {
    body = JSON.parse(text);
  } catch {
    return text as unknown as T;
  }
  return unwrapApiResponse<T>(body, response.status);
}

export async function apiForm<T>(path: string, form: FormData): Promise<T> {
  const response = await sendRequest(path, { method: "POST", body: form });
  if (response.status === 204) return undefined as T;
  const text = await response.text();
  if (!text) return undefined as T;
  try {
    return unwrapApiResponse<T>(JSON.parse(text), response.status);
  } catch {
    return text as unknown as T;
  }
}

export async function apiBlob(path: string): Promise<Blob> {
  const response = await sendRequest(path);
  return response.blob();
}

export function cleanParams(
  params: Record<string, string | number | boolean | undefined>,
): string {
  const search = new URLSearchParams();
  Object.entries(params).forEach(([k, v]) => {
    if (v !== undefined && v !== "") search.set(k, String(v));
  });
  return search.toString();
}

/** Chuẩn hoá page envelope giữa SRS (`items/total`) và Spring Page (`content/totalElements`). */
export function unwrapPage<T>(raw: unknown): {
  items: T[];
  total: number;
  offset: number;
  limit: number;
} {
  const record = asRecord(raw) ?? {};
  const items = Array.isArray(raw)
    ? raw
    : Array.isArray(record.items)
      ? record.items
      : Array.isArray(record.content)
        ? record.content
        : Array.isArray(record.records)
          ? record.records
          : [];

  const numberFrom = (...values: unknown[]): number | undefined => {
    for (const value of values) {
      if (typeof value === "number" && Number.isFinite(value)) return value;
      if (typeof value === "string" && value.trim() && Number.isFinite(Number(value))) {
        return Number(value);
      }
    }
    return undefined;
  };

  return {
    items: items as T[],
    total: numberFrom(record.total, record.totalElements, record.totalItems) ?? items.length,
    offset: numberFrom(record.offset, record.page, record.number) ?? 0,
    limit: numberFrom(record.limit, record.size, record.pageSize) ?? items.length,
  };
}
