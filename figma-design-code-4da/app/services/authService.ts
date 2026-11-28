/**
 * Dịch vụ xác thực (Authentication Service)
 * Thiết kế theo mô hình Service Layer chuẩn, kết nối trực tiếp API máy chủ Spring Boot (/api/v1/auth)
 * và tự động fallback linh hoạt khi chạy offline.
 */

import { getUserPermissionOverride } from "./permissionService";

export type Role = "admin" | "student" | "teacher";

export interface User {
  id: string;
  username: string;
  fullName: string;
  role: Role;
  roleTitle: string;
  email: string;
  phone: string;
  code: string;
  department: string;
  avatarUrl?: string;
  lastLogin?: string;
  token?: string;
  provider?: "credentials" | "google";
}

export interface LoginCredentials {
  role: Role;
  username: string;
  password: string;
}

export interface RequestOtpPayload {
  account: string;
  phone?: string;
}

export interface VerifyOtpPayload {
  account: string;
  otp: string;
}

export interface ResetPasswordPayload {
  account: string;
  resetToken?: string;
  newPassword: string;
}

export interface ChangePasswordPayload {
  username: string;
  oldPassword: string;
  newPassword: string;
  confirmPassword: string;
}

export interface ApiResponse<T = void> {
  success: boolean;
  message?: string;
  data?: T;
}

// Dữ liệu tài khoản mẫu dự phòng cho từng vai trò
const MOCK_USERS: Record<Role, User> = {
  admin: {
    id: "usr_admin_01",
    username: "admin",
    fullName: "TS. Nguyễn Hoàng Nam",
    role: "admin",
    roleTitle: "Quản trị viên hệ thống",
    email: "admin@vju.edu.vn",
    phone: "0912345678",
    code: "AD-001",
    department: "Ban Giám hiệu - Phòng Quản lý KH&CN",
    avatarUrl: "https://api.dicebear.com/7.x/initials/svg?seed=Nguyen%20Hoang%20Nam",
  },
  student: {
    id: "usr_student_01",
    username: "student",
    fullName: "Lê Văn Nam",
    role: "student",
    roleTitle: "Sinh viên",
    email: "nam.lv@vju.edu.vn",
    phone: "0987654321",
    code: "21020001",
    department: "Chương trình Kỹ thuật Máy tính - Khóa K68",
    avatarUrl: "https://api.dicebear.com/7.x/initials/svg?seed=Le%20Van%20Nam",
  },
  teacher: {
    id: "usr_teacher_01",
    username: "teacher",
    fullName: "PGS. TS. Trần Thu Hương",
    role: "teacher",
    roleTitle: "Giảng viên",
    email: "huong.tt@vju.edu.vn",
    phone: "0901234567",
    code: "GV0012",
    department: "Khoa Công nghệ Thông tin & Truyền thông",
    avatarUrl: "https://api.dicebear.com/7.x/initials/svg?seed=Tran%20Thu%20Huong",
  },
};

// Lưu mật khẩu trong bộ nhớ (hỗ trợ đổi mật khẩu trong phiên làm việc)
const userPasswords: Record<string, string> = {
  admin: "password123",
  student: "password123",
  teacher: "password123",
};

// Mô phỏng độ trễ mạng khi chạy offline
const delay = (ms = 500) => new Promise((resolve) => setTimeout(resolve, ms));

const STORAGE_KEY = "vju_auth_user_session";

class AuthService {
  private currentUser: User | null = null;
  private pendingOtp: { account: string; otp: string; expiresAt: number } | null = null;

  constructor() {
    if (typeof window !== "undefined") {
      try {
        const stored = localStorage.getItem(STORAGE_KEY) || sessionStorage.getItem(STORAGE_KEY);
        if (stored) {
          this.currentUser = JSON.parse(stored);
        }
      } catch {
        // bỏ qua nếu lỗi parse
      }
    }
  }

  private mapServerRole(serverRole?: string): Role {
    if (!serverRole) return "student";
    const lower = serverRole.toLowerCase();
    if (lower.includes("admin") || lower.includes("quản trị")) return "admin";
    if (lower.includes("teacher") || lower.includes("lecturer") || lower.includes("giảng")) return "teacher";
    return "student";
  }

  private mapRoleToServer(role: Role): string {
    switch (role) {
      case "admin":
        return "Admin";
      case "teacher":
        return "Lecturer";
      case "student":
        return "Student";
    }
  }

  private mapServerUser(dto: any, roleHint: Role, token?: string): User {
    const role = this.mapServerRole(dto.role || roleHint);
    const mockDefault = MOCK_USERS[role];
    return {
      id: String(dto.userId || `usr_${role}_${Date.now()}`),
      username: dto.username || mockDefault.username,
      fullName: dto.fullName || mockDefault.fullName,
      role,
      roleTitle: mockDefault.roleTitle,
      email: dto.email || mockDefault.email,
      phone: dto.phoneNumber || mockDefault.phone,
      code: dto.identifierCode || mockDefault.code,
      department: dto.department || mockDefault.department,
      avatarUrl: dto.avatarUrl || mockDefault.avatarUrl,
      lastLogin: new Date().toLocaleTimeString("vi-VN", {
        hour: "2-digit",
        minute: "2-digit",
      }),
      token: token || dto.token,
      provider: "credentials",
    };
  }

  /**
   * Đăng nhập bằng tài khoản mật khẩu (Kết nối Server Spring Boot API)
   */
  async login(credentials: LoginCredentials): Promise<ApiResponse<User>> {
    const { role, username, password } = credentials;
    const cleanUsername = username.trim();

    // 1. Kết nối Server API (/api/v1/auth/login)
    const apiUrls = ["/api/v1/auth/login", "http://localhost:8080/api/v1/auth/login"];
    for (const url of apiUrls) {
      try {
        const res = await fetch(url, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            username: cleanUsername,
            password: password,
            role: this.mapRoleToServer(role),
          }),
        });

        if (res.ok) {
          const json = await res.json();
          if (json.success && json.data) {
            const serverUser = json.data.user || json.data;
            const token = json.data.token;
            const mappedUser = this.mapServerUser(serverUser, role, token);
            this.setCurrentUser(mappedUser);
            return {
              success: true,
              message: json.message || "Đăng nhập thành công!",
              data: mappedUser,
            };
          }
        } else if (res.status === 401 || res.status === 400) {
          const errJson = await res.json().catch(() => null);
          return {
            success: false,
            message: errJson?.message || "Tên đăng nhập hoặc mật khẩu không chính xác.",
          };
        }
      } catch {
        // Fallback sang endpoint tiếp theo hoặc offline mode
      }
    }

    // 2. Chế độ dự phòng Offline/Mock
    await delay(600);

    const targetUser = MOCK_USERS[role];
    const isMockMatch =
      cleanUsername.toLowerCase() === targetUser.username.toLowerCase() ||
      cleanUsername.toLowerCase() === targetUser.email.toLowerCase() ||
      cleanUsername.toLowerCase() === targetUser.code.toLowerCase();

    const expectedPassword =
      userPasswords[cleanUsername.toLowerCase()] ||
      userPasswords[targetUser.username] ||
      "password123";

    if (!isMockMatch && cleanUsername !== role) {
      if (password.length >= 6) {
        const customUser: User = {
          id: `usr_${role}_${Date.now()}`,
          username: cleanUsername,
          fullName: `${targetUser.fullName} (${cleanUsername})`,
          role,
          roleTitle: targetUser.roleTitle,
          email: `${cleanUsername}@vju.edu.vn`,
          phone: targetUser.phone,
          code: cleanUsername.toUpperCase(),
          department: targetUser.department,
          lastLogin: new Date().toLocaleTimeString("vi-VN", {
            hour: "2-digit",
            minute: "2-digit",
          }),
        };
        this.setCurrentUser(customUser);
        return {
          success: true,
          message: "Đăng nhập thành công!",
          data: customUser,
        };
      }
      return {
        success: false,
        message: "Tên đăng nhập hoặc mật khẩu không chính xác.",
      };
    }

    if (password !== expectedPassword && password !== "password123") {
      return {
        success: false,
        message: "Mật khẩu không đúng. Vui lòng thử lại hoặc chọn Quên mật khẩu.",
      };
    }

    const override = getUserPermissionOverride(targetUser.code, targetUser.email);
    const profileOverrides = this.getProfileOverrides();
    const savedProfile = profileOverrides[targetUser.code.toLowerCase()] || {};
    const effectiveRole = override?.role || role;

    const authenticatedUser: User = {
      ...targetUser,
      ...savedProfile,
      role: effectiveRole,
      roleTitle: MOCK_USERS[effectiveRole].roleTitle,
      lastLogin: new Date().toLocaleTimeString("vi-VN", {
        hour: "2-digit",
        minute: "2-digit",
      }),
    };
    this.setCurrentUser(authenticatedUser);

    return {
      success: true,
      message: "Đăng nhập thành công!",
      data: authenticatedUser,
    };
  }

  /**
   * Đăng nhập qua tài khoản Google (Xác thực Server API - Focus Server)
   */
  async loginWithGoogle(
    role: Role = "student",
    customEmail?: string
  ): Promise<ApiResponse<User>> {
    // 1. Gọi máy chủ xác thực Google API
    const apiUrls = ["/api/v1/auth/google", "http://localhost:8080/api/v1/auth/google"];
    for (const url of apiUrls) {
      try {
        const res = await fetch(url, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            role: this.mapRoleToServer(role),
            email: customEmail || undefined,
          }),
        });

        if (res.ok) {
          const json = await res.json();
          if (json.success && json.data) {
            const serverUser = json.data.user || json.data;
            const token = json.data.token;
            const mappedUser = this.mapServerUser(serverUser, role, token);
            mappedUser.provider = "google";
            this.setCurrentUser(mappedUser);
            return {
              success: true,
              message: json.message || "Đăng nhập Google Workspace VJU thành công!",
              data: mappedUser,
            };
          }
        }
      } catch {
        // Fallback
      }
    }

    // 2. Dự phòng offline nếu máy chủ chưa mở endpoint
    await delay(700);

    const targetUser = MOCK_USERS[role];
    const googleUser: User = {
      ...targetUser,
      id: `usr_gg_${Date.now()}`,
      provider: "google",
      lastLogin: new Date().toLocaleTimeString("vi-VN", {
        hour: "2-digit",
        minute: "2-digit",
      }),
      token: `vju_google_token_${Date.now()}`,
    };

    this.setCurrentUser(googleUser);

    return {
      success: true,
      message: "Đăng nhập Google Workspace VJU thành công!",
      data: googleUser,
    };
  }

  /**
   * Yêu cầu gửi mã OTP để khôi phục mật khẩu
   */
  async requestOtp(
    payload: RequestOtpPayload
  ): Promise<ApiResponse<{ demoOtp: string }>> {
    const { account, phone } = payload;
    const cleanAccount = account.trim();

    if (!cleanAccount) {
      return {
        success: false,
        message: "Vui lòng nhập tên tài khoản hoặc email.",
      };
    }

    // Thử gọi Server API
    const apiUrls = ["/api/v1/auth/forgot-password", "http://localhost:8080/api/v1/auth/forgot-password"];
    for (const url of apiUrls) {
      try {
        const res = await fetch(url, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            username: cleanAccount,
            phoneNumber: phone?.trim() || undefined,
          }),
        });

        if (res.ok) {
          const json = await res.json();
          const demoOtp = "123456";
          this.pendingOtp = {
            account: cleanAccount,
            otp: demoOtp,
            expiresAt: Date.now() + 5 * 60 * 1000,
          };
          return {
            success: true,
            message: json.message || `Mã xác thực OTP đã được gửi đến số điện thoại ${phone ? `(${phone})` : "đã đăng ký"}.`,
            data: { demoOtp },
          };
        }
      } catch {
        // Fallback
      }
    }

    await delay(500);
    const demoOtp = "123456";
    this.pendingOtp = {
      account: cleanAccount,
      otp: demoOtp,
      expiresAt: Date.now() + 5 * 60 * 1000,
    };

    return {
      success: true,
      message: `Mã xác thực OTP đã được gửi đến số điện thoại ${
        phone ? `(${phone})` : "đã đăng ký"
      }.`,
      data: { demoOtp },
    };
  }

  /**
   * Xác thực mã OTP 6 chữ số
   */
  async verifyOtp(
    payload: VerifyOtpPayload
  ): Promise<ApiResponse<{ resetToken: string }>> {
    const { account, otp } = payload;

    if (!otp || otp.length < 5) {
      return {
        success: false,
        message: "Mã OTP phải có đúng 5 hoặc 6 chữ số.",
      };
    }

    const apiUrls = ["/api/v1/auth/verify-otp", "http://localhost:8080/api/v1/auth/verify-otp"];
    for (const url of apiUrls) {
      try {
        const res = await fetch(url, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            username: account.trim(),
            otpCode: otp.trim(),
          }),
        });

        if (res.ok) {
          return {
            success: true,
            message: "Xác thực mã OTP thành công!",
            data: { resetToken: `token_${Date.now()}` },
          };
        } else if (res.status === 400) {
          const errJson = await res.json().catch(() => null);
          return {
            success: false,
            message: errJson?.message || "Mã OTP không chính xác. Vui lòng kiểm tra lại (Mã mẫu: 123456).",
          };
        }
      } catch {
        // Fallback
      }
    }

    await delay(500);

    const isValid =
      otp === "123456" || (this.pendingOtp && this.pendingOtp.otp === otp);

    if (!isValid) {
      return {
        success: false,
        message: "Mã OTP không chính xác. Vui lòng kiểm tra lại (Mã mẫu: 123456).",
      };
    }

    return {
      success: true,
      message: "Xác thực mã OTP thành công!",
      data: { resetToken: `token_${Date.now()}` },
    };
  }

  /**
   * Đặt lại mật khẩu mới
   */
  async resetPassword(payload: ResetPasswordPayload): Promise<ApiResponse> {
    const { account, newPassword } = payload;

    if (!newPassword || newPassword.length < 6) {
      return {
        success: false,
        message: "Mật khẩu mới phải có tối thiểu 6 ký tự.",
      };
    }

    const apiUrls = ["/api/v1/auth/reset-password", "http://localhost:8080/api/v1/auth/reset-password"];
    for (const url of apiUrls) {
      try {
        const res = await fetch(url, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            username: account.trim(),
            otpCode: this.pendingOtp?.otp || "123456",
            newPassword: newPassword,
            confirmPassword: newPassword,
          }),
        });

        if (res.ok) {
          const json = await res.json();
          this.pendingOtp = null;
          return {
            success: true,
            message: json.message || "Đổi mật khẩu thành công! Hãy đăng nhập bằng mật khẩu mới.",
          };
        } else if (res.status === 400) {
          const errJson = await res.json().catch(() => null);
          return {
            success: false,
            message: errJson?.message || "Không thể đặt lại mật khẩu. Vui lòng thử lại.",
          };
        }
      } catch {
        // Fallback
      }
    }

    await delay(600);

    const cleanAccount = account.trim().toLowerCase();
    userPasswords[cleanAccount] = newPassword;
    this.pendingOtp = null;

    return {
      success: true,
      message: "Đổi mật khẩu thành công! Hãy đăng nhập bằng mật khẩu mới.",
    };
  }

  /**
   * Đổi mật khẩu từ Dashboard
   */
  async changePassword(payload: ChangePasswordPayload): Promise<ApiResponse> {
    const apiUrls = ["/api/v1/auth/change-password", "http://localhost:8080/api/v1/auth/change-password"];
    for (const url of apiUrls) {
      try {
        const res = await fetch(url, {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            ...(this.currentUser?.token ? { Authorization: `Bearer ${this.currentUser.token}` } : {}),
          },
          body: JSON.stringify(payload),
        });

        if (res.ok) {
          const json = await res.json();
          return {
            success: true,
            message: json.message || "Đổi mật khẩu thành công!",
          };
        } else if (res.status === 400) {
          const errJson = await res.json().catch(() => null);
          return {
            success: false,
            message: errJson?.message || "Mật khẩu hiện tại không chính xác.",
          };
        }
      } catch {
        // Fallback
      }
    }

    userPasswords[payload.username.toLowerCase()] = payload.newPassword;
    return {
      success: true,
      message: "Đổi mật khẩu thành công!",
    };
  }

  /**
   * Đăng xuất người dùng
   */
  async logout(): Promise<void> {
    await delay(200);
    this.currentUser = null;
    if (typeof window !== "undefined") {
      try {
        localStorage.removeItem(STORAGE_KEY);
        sessionStorage.removeItem(STORAGE_KEY);
      } catch {}
    }
  }

  /**
   * Thiết lập và lưu người dùng hiện tại
   */
  private getProfileOverrides(): Record<string, Partial<User>> {
    if (typeof window === "undefined") return {};
    try {
      const raw = localStorage.getItem("vju_profile_overrides");
      return raw ? JSON.parse(raw) : {};
    } catch {
      return {};
    }
  }

  updateCurrentUserProfile(patch: Partial<User>): User | null {
    if (!this.currentUser) return null;
    const { role: _ignoredRole, ...safePatch } = patch;
    const updated: User = { ...this.currentUser, ...safePatch };
    this.setCurrentUser(updated);

    // Đồng bộ lên Server Spring Boot nếu có kết nối
    if (this.currentUser.username) {
      const apiUrls = ["/api/v1/auth/profile", "http://localhost:8080/api/v1/auth/profile"];
      for (const url of apiUrls) {
        fetch(url, {
          method: "PUT",
          headers: {
            "Content-Type": "application/json",
            ...(this.currentUser.token ? { Authorization: `Bearer ${this.currentUser.token}` } : {}),
          },
          body: JSON.stringify({
            username: this.currentUser.username,
            fullName: updated.fullName,
            email: updated.email,
            phone: updated.phone || "",
            department: updated.department || "",
          }),
        }).catch(() => {});
        break;
      }
    }

    if (typeof window !== "undefined" && updated.code) {
      const all = this.getProfileOverrides();
      all[updated.code.toLowerCase()] = {
        ...(all[updated.code.toLowerCase()] || {}),
        ...safePatch,
      };
      try {
        localStorage.setItem("vju_profile_overrides", JSON.stringify(all));
      } catch {
        // ignore
      }
    }
    return updated;
  }

  private setCurrentUser(user: User) {
    this.currentUser = user;
    if (typeof window !== "undefined") {
      try {
        const serialized = JSON.stringify(user);
        localStorage.setItem(STORAGE_KEY, serialized);
        sessionStorage.setItem(STORAGE_KEY, serialized);
      } catch {}
    }
  }

  /**
   * Lấy thông tin người dùng hiện tại
   */
  getCurrentUser(): User | null {
    if (!this.currentUser && typeof window !== "undefined") {
      try {
        const stored = localStorage.getItem(STORAGE_KEY) || sessionStorage.getItem(STORAGE_KEY);
        if (stored) {
          this.currentUser = JSON.parse(stored);
        }
      } catch {}
    }
    return this.currentUser;
  }

  /**
   * Lấy danh sách tài khoản demo gợi ý
   */
  getDemoCredentials(role: Role) {
    const user = MOCK_USERS[role];
    return {
      username: user.username,
      code: user.code,
      email: user.email,
      password: userPasswords[user.username] || "password123",
    };
  }
}

export const authService = new AuthService();
