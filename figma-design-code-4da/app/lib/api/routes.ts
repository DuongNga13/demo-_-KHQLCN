import type { PermissionModuleKey } from "@/types";

export const API_BASE = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080/api/v1";

export const API_ROUTES = {
  auth: {
    csrf: "/auth/csrf",
    login: "/auth/login",
    google: "/auth/google",
    forgotPassword: "/auth/forgot-password",
    verifyOtp: "/auth/verify-otp",
    resetPassword: "/auth/reset-password",
    logout: "/auth/logout",
    changePassword: "/auth/change-password",
    me: "/auth/me",
    updateProfile: "/auth/profile",
  },
  users: {
    list: "/users",
    detail: (id: string) => `/users/${id}`,
    status: (id: string) => `/users/${id}/status`,
    permissions: (id: string) => `/users/${id}/permissions`,
    myEffectivePermissions: "/users/me/effective-permissions",
  },
  dashboard: {
    overview: "/dashboard/overview",
    tasks: "/dashboard/tasks",
    task: (id: string) => `/dashboard/tasks/${id}`,
  },
  resources: {
    courses: "/courses",
    course: (code: string) => `/courses/${code}`,
    publications: "/publications",
    publication: (id: string) => `/publications/${id}`,
    conferences: "/conferences",
    conference: (id: string) => `/conferences/${id}`,
    lecturerProfiles: "/lecturers/profiles",
    lecturerProfile: (userId: string) => `/lecturers/profiles/${userId}`,
    projects: "/projects",
    project: (id: string) => `/projects/${id}`,
    projectSubmit: (id: string) => `/projects/${id}/submit`,
    guidance: "/guidance",
    guidanceItem: (id: string) => `/guidance/${id}`,
  },
  accounts: {
    list: "/accounts",
    detail: (id: string) => `/accounts/${id}`,
    permissions: (id: string) => `/accounts/${id}/permissions`,
  },
  modules: {
    collection: (moduleKey: Exclude<PermissionModuleKey, "accounts">) =>
      `/modules/${moduleKey}`,
    item: (moduleKey: Exclude<PermissionModuleKey, "accounts">, id: string) =>
      `/modules/${moduleKey}/${id}`,
    approve: (moduleKey: Exclude<PermissionModuleKey, "accounts">, id: string) =>
      `/modules/${moduleKey}/${id}/approve`,
    supplement: (moduleKey: Exclude<PermissionModuleKey, "accounts">, id: string) =>
      `/modules/${moduleKey}/${id}/supplement`,
  },
  notifications: {
    list: "/notifications",
    readAll: "/notifications/read-all",
    read: (id: string) => `/notifications/${id}/read`,
    remove: (id: string) => `/notifications/${id}`,
  },
  statistics: {
    overview: "/statistics/overview",
  },
  attachments: {
    upload: "/attachments",
    download: (id: string) => `/attachments/${id}`,
  },
  auditLogs: {
    list: "/audit-logs",
  },
} as const;
