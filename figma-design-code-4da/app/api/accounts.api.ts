import { api, API_ROUTES, cleanParams, unwrapPage } from "@/lib/api";
import { normalizeRole, roleLabelVi, toBackendRole } from "@/lib/roles";
import type {
  AccountRecord,
  EffectivePermissionsResponse,
  Role,
  RolePermissionMap,
} from "@/types";

function asRecord(value: unknown): Record<string, unknown> | null {
  return value !== null && typeof value === "object" && !Array.isArray(value)
    ? (value as Record<string, unknown>)
    : null;
}

function text(...values: unknown[]): string {
  for (const value of values) {
    if (typeof value === "string" && value.trim()) return value.trim();
    if (typeof value === "number") return String(value);
  }
  return "";
}

/** Backend trả `status = "Hoạt động" | "Tạm khóa"`; FE dùng active/locked/inactive. */
function normalizeStatus(value: unknown): AccountRecord["status"] {
  const normalized = text(value).toLowerCase();
  if (
    normalized === "active" ||
    normalized.includes("hoạt động") ||
    normalized.includes("hoat dong")
  ) {
    return "active";
  }
  if (
    normalized === "pending" ||
    normalized.includes("chờ duyệt") ||
    normalized.includes("cho duyet")
  ) {
    return "pending";
  }
  if (
    normalized === "locked" ||
    normalized.includes("tạm khóa") ||
    normalized.includes("tam khoa")
  ) {
    return "locked";
  }
  return "inactive";
}

export interface LecturerWorksResponse {
  user: Record<string, unknown>;
  profile: Record<string, unknown>;
  summary: {
    projectCount: number;
    publicationCount: number;
    guidanceCount: number;
    candidateCount: number;
    totalWorks: number;
  };
  projects: Array<{ id: number; code?: string; title?: string; type?: string; status?: string }>;
  publications: Array<{ id: number; title?: string; type?: string; venue?: string; status?: string }>;
  guidances: Array<{ id: number; title?: string; type?: string; studentName?: string; status?: string }>;
  candidates: Array<{ id: number; name?: string; title?: string; cohort?: string; status?: string }>;
}

export function normalizeAccount(rawAccount: unknown, index = 0): AccountRecord {
  const raw = asRecord(rawAccount) ?? {};
  const role = normalizeRole(raw.role ?? raw.roleKey ?? raw.roleName ?? raw.effectiveRole);
  const status = normalizeStatus(raw.status);
  return {
    id: text(raw.id, raw.userId, raw.username),
    stt: text(raw.stt) || String(index + 1),
    unit: text(raw.unit, raw.department, raw.faculty),
    code: text(raw.code, raw.identifierCode, raw.userCode),
    fullName: text(raw.fullName, raw.name),
    email: text(raw.email),
    phone: text(raw.phone, raw.phoneNumber),
    role: roleLabelVi(role),
    roleKey: role,
    status,
    statusText:
      status === "active"
        ? "Hoạt động"
        : status === "pending"
          ? "Chờ duyệt"
          : status === "locked"
            ? "Tạm khóa"
            : "Ngừng hoạt động",
    notes: text(raw.notes, raw.note) || undefined,
    approvalStatus: (raw.approvalStatus as AccountRecord["approvalStatus"]) ?? undefined,
    attachment: (raw.attachment as AccountRecord["attachment"]) ?? undefined,
  };
}

function toBackendAccountPayload(payload: Record<string, unknown>) {
  const next = withBackendRole({ ...payload });
  if (payload.unit !== undefined) next.department = payload.unit;
  if (payload.code !== undefined) next.identifierCode = payload.code;
  if (payload.phone !== undefined) next.phoneNumber = payload.phone;
  if (payload.fullName !== undefined) next.fullName = payload.fullName;
  return next;
}

function normalizePermissionResponse(
  response: EffectivePermissionsResponse,
): EffectivePermissionsResponse {
  return { ...response, effectiveRole: normalizeRole(response.effectiveRole) };
}

/** Chuyển nhãn vai trò của form (Quản trị viên/Giảng viên/Sinh viên) sang role BE. */
function withBackendRole(payload: Record<string, unknown>): Record<string, unknown> {
  if (!payload || payload.role === undefined || payload.role === null || payload.role === "") {
    return payload;
  }
  return { ...payload, role: toBackendRole(payload.role) };
}

export const accountsApi = {
  list: async (
    params: { search?: string; filter?: string; offset?: number; limit?: number } = {},
  ) => {
    const qs = cleanParams({
      ...params,
      page: Math.floor((params.offset ?? 0) / Math.max(1, params.limit ?? 200)),
      size: params.limit ?? 200,
      keyword: params.search,
    });
    const page = await api<unknown>(
      `${API_ROUTES.users.list}${qs ? `?${qs}` : ""}`,
    );
    const normalized = unwrapPage<unknown>(page);
    const offset = params.offset ?? 0;
    return {
      ...normalized,
      items: normalized.items.map((item, idx) => normalizeAccount(item, offset + idx)),
    };
  },
  create: async (payload: Record<string, unknown>) => {
    const res = await api<{ item?: unknown } | unknown>(API_ROUTES.users.list, {
      method: "POST",
      body: JSON.stringify(toBackendAccountPayload(payload)),
    });
    const record = asRecord(res);
    return { item: normalizeAccount(record?.item ?? res) };
  },
  update: async (id: string, patch: Record<string, unknown>) => {
    const res = await api<{ item?: unknown } | unknown>(API_ROUTES.users.detail(id), {
      method: "PUT",
      body: JSON.stringify(toBackendAccountPayload(patch)),
    });
    const record = asRecord(res);
    return { item: normalizeAccount(record?.item ?? res) };
  },
  setStatus: async (id: string, status: "active" | "locked") => {
    const res = await api<{ item?: unknown } | unknown>(API_ROUTES.users.status(id), {
      method: "PATCH",
      body: JSON.stringify({ status }),
    });
    const record = asRecord(res);
    return { item: normalizeAccount(record?.item ?? res) };
  },
  remove: (id: string) =>
    api<void>(API_ROUTES.users.detail(id), { method: "DELETE" }),
  getPermissions: async (id: string) =>
    normalizePermissionResponse(
      await api<EffectivePermissionsResponse>(API_ROUTES.users.permissions(id)),
    ),
  savePermissions: async (id: string, payload: { role: Role; modules: RolePermissionMap }) =>
    normalizePermissionResponse(
      await api<EffectivePermissionsResponse>(API_ROUTES.users.permissions(id), {
        method: "PUT",
        body: JSON.stringify({ ...payload, role: toBackendRole(payload.role) }),
      }),
    ),
  approve: async (id: string) => {
    const res = await api<{ item?: unknown } | unknown>(`${API_ROUTES.users.list}/${id}/approve`, {
      method: "PATCH",
    });
    const record = asRecord(res);
    return { item: normalizeAccount(record?.item ?? res) };
  },
  reject: async (id: string) => {
    const res = await api<{ item?: unknown } | unknown>(`${API_ROUTES.users.list}/${id}/reject`, {
      method: "PATCH",
    });
    const record = asRecord(res);
    return { item: normalizeAccount(record?.item ?? res) };
  },
  getWorks: (id: string) =>
    api<LecturerWorksResponse>(`${API_ROUTES.users.list}/${id}/works`),
};
