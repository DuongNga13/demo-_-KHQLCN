/**
 * Dịch vụ xác thực (Authentication Service)
 * Thiết kế theo mô hình Service Layer tách biệt, sẵn sàng chuyển đổi từ Mock sang API thật.
 */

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
  lastLogin?: string;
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

export interface ApiResponse<T = void> {
  success: boolean;
  message?: string;
  data?: T;
}

// Dữ liệu tài khoản mẫu cho từng vai trò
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
  },
};

// Lưu mật khẩu trong bộ nhớ (hỗ trợ đổi mật khẩu trong phiên làm việc)
const userPasswords: Record<string, string> = {
  admin: "password123",
  student: "password123",
  teacher: "password123",
};

// Mô phỏng độ trễ mạng
const delay = (ms = 600) => new Promise((resolve) => setTimeout(resolve, ms));

class AuthService {
  private currentUser: User | null = null;
  private pendingOtp: { account: string; otp: string; expiresAt: number } | null = null;

  /**
   * Đăng nhập người dùng theo vai trò
   */
  async login(credentials: LoginCredentials): Promise<ApiResponse<User>> {
    await delay(700);

    const { role, username, password } = credentials;
    const cleanUsername = username.trim().toLowerCase();

    // Tìm user phù hợp
    const targetUser = MOCK_USERS[role];
    const isMockMatch =
      cleanUsername === targetUser.username.toLowerCase() ||
      cleanUsername === targetUser.email.toLowerCase() ||
      cleanUsername === targetUser.code.toLowerCase();

    // Kiểm tra mật khẩu (chấp nhận mật khẩu đã lưu hoặc mặc định "password123" cho tài khoản mẫu)
    const expectedPassword = userPasswords[cleanUsername] || userPasswords[targetUser.username] || "password123";

    if (!isMockMatch && cleanUsername !== role) {
      // Cho phép đăng nhập linh hoạt nếu người dùng nhập tài khoản bất kỳ hợp lệ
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
          lastLogin: new Date().toLocaleTimeString("vi-VN", { hour: "2-digit", minute: "2-digit" }),
        };
        this.currentUser = customUser;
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

    const authenticatedUser: User = {
      ...targetUser,
      lastLogin: new Date().toLocaleTimeString("vi-VN", { hour: "2-digit", minute: "2-digit" }),
    };
    this.currentUser = authenticatedUser;

    return {
      success: true,
      message: "Đăng nhập thành công!",
      data: authenticatedUser,
    };
  }

  /**
   * Yêu cầu gửi mã OTP để khôi phục mật khẩu
   */
  async requestOtp(payload: RequestOtpPayload): Promise<ApiResponse<{ demoOtp: string }>> {
    await delay(600);

    const { account, phone } = payload;
    const cleanAccount = account.trim();

    if (!cleanAccount) {
      return {
        success: false,
        message: "Vui lòng nhập tên tài khoản hoặc email.",
      };
    }

    // Mã OTP cố định mẫu để tiện kiểm thử nhanh chóng
    const demoOtp = "123456";
    this.pendingOtp = {
      account: cleanAccount,
      otp: demoOtp,
      expiresAt: Date.now() + 5 * 60 * 1000, // 5 phút
    };

    return {
      success: true,
      message: `Mã xác thực OTP đã được gửi đến số điện thoại ${phone ? `(${phone})` : "đã đăng ký"}.`,
      data: { demoOtp },
    };
  }

  /**
   * Xác thực mã OTP 6 chữ số
   */
  async verifyOtp(payload: VerifyOtpPayload): Promise<ApiResponse<{ resetToken: string }>> {
    await delay(500);

    const { account, otp } = payload;

    if (!otp || otp.length !== 6) {
      return {
        success: false,
        message: "Mã OTP phải có đúng 6 chữ số.",
      };
    }

    // Chấp nhận mã demo "123456" hoặc mã đã sinh ra
    const isValid = otp === "123456" || (this.pendingOtp && this.pendingOtp.otp === otp);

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
    await delay(700);

    const { account, newPassword } = payload;

    if (!newPassword || newPassword.length < 6) {
      return {
        success: false,
        message: "Mật khẩu mới phải có tối thiểu 6 ký tự.",
      };
    }

    // Cập nhật mật khẩu trong mock state
    const cleanAccount = account.trim().toLowerCase();
    userPasswords[cleanAccount] = newPassword;

    // Reset pending OTP
    this.pendingOtp = null;

    return {
      success: true,
      message: "Đổi mật khẩu thành công! Hãy đăng nhập bằng mật khẩu mới.",
    };
  }

  /**
   * Đăng xuất người dùng
   */
  async logout(): Promise<void> {
    await delay(200);
    this.currentUser = null;
  }

  /**
   * Lấy thông tin người dùng hiện tại
   */
  getCurrentUser(): User | null {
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
