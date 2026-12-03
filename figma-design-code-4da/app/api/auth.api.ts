import { api, API_ROUTES, setAccessToken } from "@/lib/api";
import type {
  EffectivePermissionsResponse,
  LoginCredentials,
  RequestOtpPayload,
  ResetPasswordPayload,
  Role,
  User,
  VerifyOtpPayload,
} from "@/types";

export const authApi = {
  csrf: () => api<{ token: string }>(API_ROUTES.auth.csrf),
  me: () => api<{ user: User }>(API_ROUTES.auth.me),
  login: async (credentials: LoginCredentials) => {
    const res = await api<{ user: User; token?: string }>(API_ROUTES.auth.login, {
      method: "POST",
      body: JSON.stringify(credentials),
    });
    if (res?.token) setAccessToken(res.token);
    return res;
  },
  loginWithGoogle: async (role: Role, email?: string) => {
    const res = await api<{ user: User; token?: string }>(API_ROUTES.auth.google, {
      method: "POST",
      body: JSON.stringify({ role, email }),
    });
    if (res?.token) setAccessToken(res.token);
    return res;
  },
  logout: () => api<void>(API_ROUTES.auth.logout, { method: "POST" }),
  requestOtp: (payload: RequestOtpPayload) =>
    api<{ otpPreview?: string }>(API_ROUTES.auth.forgotPassword, {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  verifyOtp: (payload: VerifyOtpPayload) =>
    api<{ resetToken: string }>(API_ROUTES.auth.verifyOtp, {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  resetPassword: (payload: ResetPasswordPayload) =>
    api<{ updated: boolean }>(API_ROUTES.auth.resetPassword, {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  changePassword: (currentPassword: string, newPassword: string) =>
    api<{ updated: boolean }>(API_ROUTES.auth.changePassword, {
      method: "POST",
      body: JSON.stringify({ currentPassword, newPassword }),
    }),
  updateMyProfile: (patch: Partial<Pick<User, "fullName" | "email" | "phone" | "department">>) =>
    api<{ user: User }>(API_ROUTES.auth.updateProfile, {
      method: "PUT",
      body: JSON.stringify(patch),
    }),
  myEffectivePermissions: () =>
    api<EffectivePermissionsResponse>(API_ROUTES.users.myEffectivePermissions),
};
