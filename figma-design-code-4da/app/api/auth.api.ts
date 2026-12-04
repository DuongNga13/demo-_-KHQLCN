import { api, ApiError, setAccessToken } from "@/lib/api/client";
import { API_ROUTES } from "@/lib/api/routes";
import { normalizeRole, roleLabelVi, toBackendRole } from "@/lib/roles";
import type {
  EffectivePermissionsResponse,
  LoginCredentials,
  ModulePermission,
  PermissionModuleKey,
  RequestOtpPayload,
  ResetPasswordPayload,
  Role,
  RolePermissionMap,
  User,
  VerifyOtpPayload,
} from "@/types";

type JsonRecord = Record<string, unknown>;

function asRecord(value: unknown): JsonRecord | null {
  return value !== null && typeof value === "object" && !Array.isArray(value)
    ? (value as JsonRecord)
    : null;
}

function text(...values: unknown[]): string {
  for (const value of values) {
    if (typeof value === "string" && value.trim()) return value.trim();
    if (typeof value === "number") return String(value);
  }
  return "";
}

/**
 * Chuyển user DTO của Backend (`userId`, `identifierCode`, `phoneNumber`, ...)
 * về model thống nhất của Frontend.
 */
export function normalizeUser(rawUser: unknown, fallbackRole?: Role): User {
  const raw = asRecord(rawUser) ?? {};
  const role = normalizeRole(
    raw.role ?? raw.roleKey ?? raw.roleName ?? raw.effectiveRole,
    fallbackRole,
  );
  const providerValue = text(raw.provider).toLowerCase();

  return {
    id: text(raw.id, raw.userId, raw.username),
    username: text(raw.username, raw.account, raw.email),
    fullName: text(raw.fullName, raw.name, raw.username),
    role,
    roleTitle: text(raw.roleTitle, roleLabelVi(role)),
    email: text(raw.email),
    phone: text(raw.phone, raw.phoneNumber),
    code: text(raw.code, raw.identifierCode, raw.userCode),
    department: text(raw.department, raw.unit, raw.faculty),
    ...(text(raw.avatarUrl, raw.avatar) ? { avatarUrl: text(raw.avatarUrl, raw.avatar) } : {}),
    ...(text(raw.lastLogin, raw.lastLoginAt) ? { lastLogin: text(raw.lastLogin, raw.lastLoginAt) } : {}),
    ...(providerValue === "google" || providerValue === "credentials"
      ? { provider: providerValue as User["provider"] }
      : {}),
  };
}

function normalizePermission(value: unknown): ModulePermission {
  const record = asRecord(value) ?? {};
  return {
    create: Boolean(record.create ?? record.canCreate),
    edit: Boolean(record.edit ?? record.canEdit),
    delete: Boolean(record.delete ?? record.canDelete),
    approve: Boolean(record.approve ?? record.canApprove),
    scope: (text(record.scope) || undefined) as ModulePermission["scope"],
  };
}

function normalizePermissions(rawResponse: unknown): EffectivePermissionsResponse {
  const raw = asRecord(rawResponse) ?? {};
  const modulesRaw =
    asRecord(raw.modules) ??
    asRecord(raw.permissions) ??
    (asRecord(raw.data)?.modules as JsonRecord | undefined) ??
    {};

  const modules = Object.entries(modulesRaw).reduce<RolePermissionMap>(
    (acc, [key, value]) => {
      acc[key as PermissionModuleKey] = normalizePermission(value);
      return acc;
    },
    {} as RolePermissionMap,
  );

  return {
    effectiveRole: normalizeRole(raw.effectiveRole ?? raw.role ?? raw.roleName),
    modules,
  };
}

function extractAuthPayload(payload: unknown): {
  user: unknown;
  token?: string;
} {
  const record = asRecord(payload);
  if (!record) return { user: payload };

  const token = text(record.token, record.accessToken, record.jwt, record.access_token) || undefined;
  const user =
    record.user ??
    record.userInfo ??
    record.profile ??
    (asRecord(record.data)?.user as unknown) ??
    payload;

  return { user, token };
}

function applyAuthPayload(payload: unknown, fallbackRole?: Role) {
  const { user, token } = extractAuthPayload(payload);
  if (token) setAccessToken(token);
  return { user: normalizeUser(user, fallbackRole), ...(token ? { token } : {}) };
}

export const authApi = {
  csrf: () => api<{ token: string }>(API_ROUTES.auth.csrf),

  me: async () => {
    const payload = await api<unknown>(API_ROUTES.auth.me);
    const record = asRecord(payload);
    const user = record?.user ?? record?.userInfo ?? payload;
    return { user: normalizeUser(user) };
  },

  login: async (credentials: LoginCredentials) => {
    const payload = await api<unknown>(API_ROUTES.auth.login, {
      method: "POST",
      body: JSON.stringify({
        ...credentials,
        role: toBackendRole(credentials.role),
      }),
    });
    return applyAuthPayload(payload, credentials.role);
  },

  loginWithGoogle: async (role: Role, email?: string) => {
    const payload = await api<unknown>(API_ROUTES.auth.google, {
      method: "POST",
      body: JSON.stringify({ role: toBackendRole(role), email }),
    });
    return applyAuthPayload(payload, role);
  },

  logout: async () => {
    try {
      await api<void>(API_ROUTES.auth.logout, { method: "POST" });
    } finally {
      setAccessToken(null);
    }
  },

  requestOtp: (payload: RequestOtpPayload) =>
    api<{ otpPreview?: string }>(API_ROUTES.auth.forgotPassword, {
      method: "POST",
      body: JSON.stringify(payload),
    }),

  verifyOtp: async (payload: VerifyOtpPayload) => {
    const response = await api<{ resetToken?: string; token?: string }>(
      API_ROUTES.auth.verifyOtp,
      {
        method: "POST",
        body: JSON.stringify(payload),
      },
    );
    const resetToken = response?.resetToken ?? response?.token;
    if (!resetToken) {
      throw new ApiError("Mã OTP không hợp lệ hoặc đã hết hiệu lực.", 400, "OTP_INVALID");
    }
    return { ...response, resetToken };
  },

  resetPassword: (payload: ResetPasswordPayload) =>
    api<{ updated: boolean }>(API_ROUTES.auth.resetPassword, {
      method: "POST",
      body: JSON.stringify(payload),
    }),

  changePassword: (currentPassword: string, newPassword: string) =>
    api<{ updated: boolean }>(API_ROUTES.auth.changePassword, {
      method: "POST",
      body: JSON.stringify({ currentPassword, oldPassword: currentPassword, newPassword }),
    }),

  updateMyProfile: async (
    patch: Partial<Pick<User, "fullName" | "email" | "phone" | "department">>,
  ) => {
    const payload = await api<unknown>(API_ROUTES.auth.updateProfile, {
      method: "PUT",
      body: JSON.stringify({
        fullName: patch.fullName,
        email: patch.email,
        phone: patch.phone,
        phoneNumber: patch.phone,
        department: patch.department,
      }),
    });
    const record = asRecord(payload);
    const user = record?.user ?? payload;
    return { user: normalizeUser(user) };
  },

  myEffectivePermissions: async () => {
    const payload = await api<unknown>(API_ROUTES.users.myEffectivePermissions);
    return normalizePermissions(payload);
  },
};
