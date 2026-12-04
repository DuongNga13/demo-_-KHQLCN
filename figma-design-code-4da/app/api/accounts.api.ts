import { api, API_ROUTES, cleanParams } from "@/lib/api";
import { normalizeRole, toBackendRole } from "@/lib/roles";
import type {
  AccountRecord,
  EffectivePermissionsResponse,
  PageEnvelope,
  Role,
  RolePermissionMap,
} from "@/types";

function normalizeAccount(account: AccountRecord): AccountRecord {
  return {
    ...account,
    ...(account.roleKey ? { roleKey: normalizeRole(account.roleKey) } : {}),
  };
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
    const qs = cleanParams(params);
    const page = await api<PageEnvelope<AccountRecord>>(
      `${API_ROUTES.users.list}${qs ? `?${qs}` : ""}`,
    );
    return { ...page, items: page.items.map(normalizeAccount) };
  },
  create: async (payload: Record<string, unknown>) => {
    const res = await api<{ item: AccountRecord }>(API_ROUTES.users.list, {
      method: "POST",
      body: JSON.stringify(withBackendRole(payload)),
    });
    return { ...res, item: normalizeAccount(res.item) };
  },
  update: async (id: string, patch: Record<string, unknown>) => {
    const res = await api<{ item: AccountRecord }>(API_ROUTES.users.detail(id), {
      method: "PUT",
      body: JSON.stringify(withBackendRole(patch)),
    });
    return { ...res, item: normalizeAccount(res.item) };
  },
  setStatus: async (id: string, status: "active" | "locked") => {
    const res = await api<{ item: AccountRecord }>(API_ROUTES.users.status(id), {
      method: "PATCH",
      body: JSON.stringify({ status }),
    });
    return { ...res, item: normalizeAccount(res.item) };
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
        body: JSON.stringify(payload),
      }),
    ),
};
