import type { Role } from "@/types";

/** Backend SRS dùng nhãn TitleCase, FE dùng khoá thường. Chuẩn hoá 2 chiều tại biên API. */
export type BackendRole = "Admin" | "Lecturer" | "Student";

export function normalizeRole(value: unknown, fallbackRole: Role = "student"): Role {
  const normalized = String(value ?? "")
    .trim()
    .toLowerCase();

  if (
    normalized === "admin" ||
    normalized === "administrator" ||
    normalized.includes("quản trị") ||
    normalized.includes("quan tri")
  ) {
    return "admin";
  }

  if (
    normalized === "teacher" ||
    normalized === "lecturer" ||
    normalized.includes("giảng viên") ||
    normalized.includes("giang vien")
  ) {
    return "teacher";
  }

  if (
    normalized === "student" ||
    normalized.includes("sinh viên") ||
    normalized.includes("sinh viện")
  ) {
    return "student";
  }

  return fallbackRole;
}

export function toBackendRole(value: unknown): BackendRole {
  const role = normalizeRole(value);
  if (role === "admin") return "Admin";
  if (role === "teacher") return "Lecturer";
  return "Student";
}

export function roleLabelVi(role: Role): string {
  if (role === "admin") return "Quản trị viên";
  if (role === "teacher") return "Giảng viên";
  return "Sinh viên";
}
