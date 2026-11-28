/**
 * HTTP Client dùng chung cho toàn bộ Frontend kết nối Spring Boot REST API (/api/v1)
 */

const STORAGE_KEY = "vju_auth_user_session";

export interface BackendApiResponse<T> {
  success: boolean;
  message?: string;
  data: T;
  timestamp?: string;
  errorCode?: string;
}

export interface BackendPageResponse<T> {
  content: T[];
  pageNumber?: number;
  pageSize?: number;
  totalElements?: number;
  totalPages?: number;
  last?: boolean;
}

function getAuthToken(): string | null {
  if (typeof window === "undefined") return null;
  try {
    const raw = localStorage.getItem(STORAGE_KEY) || sessionStorage.getItem(STORAGE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    return parsed?.token || null;
  } catch {
    return null;
  }
}

export async function apiRequest<T>(
  path: string,
  options: RequestInit = {}
): Promise<T> {
  const token = getAuthToken();
  const headers: Record<string, string> = {
    "Content-Type": "application/json",
    ...((options.headers as Record<string, string>) || {}),
  };

  if (token) {
    headers["Authorization"] = token.startsWith("Bearer ") ? token : `Bearer ${token}`;
  }

  const normalizedPath = path.startsWith("/api/v1")
    ? path
    : `/api/v1${path.startsWith("/") ? path : `/${path}`}`;

  const res = await fetch(normalizedPath, {
    ...options,
    headers,
  });

  if (!res.ok) {
    let errMsg = `HTTP ${res.status}`;
    try {
      const errJson = await res.json();
      if (errJson?.message) errMsg = errJson.message;
    } catch {
      // ignore parse error
    }
    throw new Error(errMsg);
  }

  if (res.status === 204) {
    return undefined as T;
  }

  const json = (await res.json()) as BackendApiResponse<T>;
  if (json && typeof json === "object" && "data" in json) {
    if (json.success === false) {
      throw new Error(json.message || "API request failed");
    }
    return json.data;
  }

  return json as unknown as T;
}

export function extractPageContent<T>(
  pageOrList: BackendPageResponse<T> | T[] | null | undefined
): T[] {
  if (!pageOrList) return [];
  if (Array.isArray(pageOrList)) return pageOrList;
  if (Array.isArray(pageOrList.content)) return pageOrList.content;
  return [];
}
