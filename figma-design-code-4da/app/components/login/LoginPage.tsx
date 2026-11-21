import { useState, useEffect, useRef } from "react";
import type { FormEvent, ReactNode, ChangeEvent, KeyboardEvent, ClipboardEvent } from "react";

import "@/styles/login.css";

import { authService } from "@/services/authService";
import type { Role, User } from "@/services/authService";

import {
  AdminIcon,
  BackArrowIcon,
  CheckCircleIcon,
  EyeIcon,
  EyeOffIcon,
  LockIcon,
  LogoutIcon,
  PhoneIcon,
  RoleArrowIcon,
  StudentIcon,
  TeacherIcon,
  UserIcon,
} from "./login-icons";

type Step = "roles" | Role | "forgot" | "otp" | "reset" | "authenticated";

const IMG = "https://api.builder.io/api/v1/image/assets/TEMP";

const SCENE = {
  ground: `${IMG}/a3e936430f2fda9660e24c569d6728b654836e3c?width=1626`,
  pond: `${IMG}/7833e0ce8cb72faf826eb58beb19babde88c8f08?width=776`,
  fish: `${IMG}/824b4985c2276e7aff6e7a85149112508c900a19?width=197`,
  branch: `${IMG}/a9e77573916d73001191c1b982b7f2e1a5604296?width=694`,
  bloom: `${IMG}/bac7f2c1fdf178f4f71417037d0a200566a1b686?width=193`,
  stem: `${IMG}/8751bf80f28b2478d925a2629bd4ed18ac0ee4a8?width=100`,
  hillsRoles: `${IMG}/208cdf7f059d831e198078ddea45cbb7afe45876?width=1218`,
  hills: `${IMG}/5534979665c5f867cdc34ed6efc97ad5c6ef90dd?width=1218`,
  reeds: `${IMG}/5477b0284bb0ea2a4972353213844bc56fcba7e9?width=495`,
  reedsTeacher: `${IMG}/170afb604042cec34ee55a8d2525d5d66f6772ea?width=495`,
  reedsRecovery: `${IMG}/32194eb32c03383c1e5ea68662491d074cc1e61d?width=495`,
};

const LOGO = `${IMG}/c77277e559dc06d5c7bceac4eedfd00fd03dcf64?width=60`;

const ROLES: {
  id: Role;
  name: string;
  desc: string;
  tag: string;
  icon: ReactNode;
}[] = [
  {
    id: "admin",
    name: "Quản trị viên",
    desc: "Quản lý sinh viên, giảng viên, chương trình đào tạo và chuẩn đầu ra",
    tag: "Cán bộ/ Ban giám hiệu",
    icon: <AdminIcon />,
  },
  {
    id: "student",
    name: "Sinh viên",
    desc: "Xem điểm, lịch học, kết quả học tập và chuẩn đầu ra của bản thân",
    tag: "Tra cứu điểm & lịch học",
    icon: <StudentIcon />,
  },
  {
    id: "teacher",
    name: "Giảng viên",
    desc: "Nhập điểm, quản lý lớp học và đánh giá chuẩn đầu ra môn học",
    tag: "Quản lý lớp & điểm",
    icon: <TeacherIcon />,
  },
];

const ROLE_TITLES: Record<Role, string> = {
  admin: "Đăng nhập Quản trị viên",
  student: "Đăng nhập Sinh viên",
  teacher: "Đăng nhập Giảng viên",
};

const USERNAME_LABELS: Record<Role, string> = {
  admin: "Tên đăng nhập hoặc Email",
  student: "Mã sinh viên hoặc Email",
  teacher: "Mã giảng viên hoặc Email",
};

const USERNAME_PLACEHOLDERS: Record<Role, string> = {
  admin: "Nhập tên đăng nhập (VD: admin)",
  student: "Nhập mã SV (VD: student hoặc 21020001)",
  teacher: "Nhập mã GV (VD: teacher hoặc GV0012)",
};

function sceneFor(step: Step, role: Role = "admin") {
  if (step === "roles") return { hills: SCENE.hillsRoles, reeds: SCENE.reeds };
  if (step === "teacher" || (step === "authenticated" && role === "teacher")) {
    return { hills: SCENE.hills, reeds: SCENE.reedsTeacher };
  }
  if (step === "forgot" || step === "otp" || step === "reset") {
    return { hills: SCENE.hills, reeds: SCENE.reedsRecovery };
  }
  return { hills: SCENE.hills, reeds: SCENE.reeds };
}

function Backdrop({ step, role }: { step: Step; role: Role }) {
  const { hills, reeds } = sceneFor(step, role);
  return (
    <div className="login-backdrop" aria-hidden="true">
      <div className="login-scene">
        <img className="scene-img scene-ground" src={SCENE.ground} alt="" />
        <img className="scene-img scene-pond" src={SCENE.pond} alt="" />
        <img className="scene-img scene-fish" src={SCENE.fish} alt="" />
        <img className="scene-img scene-reeds" src={reeds} alt="" />
        <img className="scene-img scene-branch" src={SCENE.branch} alt="" />
        <img className="scene-img scene-hills" src={hills} alt="" />
        <img className="scene-img scene-bloom" src={SCENE.bloom} alt="" />
        <img className="scene-img scene-stem" src={SCENE.stem} alt="" />
      </div>
    </div>
  );
}

function Brand() {
  return (
    <header className="login-brand">
      <img className="brand-logo" src={LOGO} alt="" />
      <div className="brand-text">
        <span className="brand-school">TRƯỜNG ĐẠI HỌC VIỆT NHẬT</span>
        <span className="brand-system">HỆ THỐNG QUẢN LÝ KHOA HỌC CÔNG NGHỆ</span>
      </div>
    </header>
  );
}

function RoleSelect({ onSelect }: { onSelect: (role: Role) => void }) {
  return (
    <section className="login-card login-card--roles">
      <h1 className="roles-title">Đăng nhập hệ thống</h1>
      <ul className="role-list">
        {ROLES.map((role) => (
          <li key={role.id}>
            <button
              type="button"
              className={`role-card role-card--${role.id}`}
              onClick={() => onSelect(role.id)}
            >
              <span className="role-icon">{role.icon}</span>
              <span className="role-name">{role.name}</span>
              <span className="role-desc">{role.desc}</span>
              <span className="role-tag">{role.tag}</span>
              <span className="role-arrow" style={{ color: "var(--role-arrow)" }}>
                <RoleArrowIcon />
              </span>
            </button>
          </li>
        ))}
      </ul>
      <p className="roles-hint">– Chọn vai trò của bạn để tiếp tục đăng nhập –</p>
    </section>
  );
}

function BackButton({ label, onClick }: { label: string; onClick: () => void }) {
  return (
    <button type="button" className="back-link" onClick={onClick}>
      <BackArrowIcon />
      {label}
    </button>
  );
}

function Field({
  label,
  required,
  icon,
  type = "text",
  placeholder,
  toggle,
  name,
  value,
  onChange,
  error,
  disabled,
  autoComplete,
}: {
  label: string;
  required?: boolean;
  icon: ReactNode;
  type?: string;
  placeholder: string;
  toggle?: boolean;
  name: string;
  value?: string;
  onChange?: (e: ChangeEvent<HTMLInputElement>) => void;
  error?: string;
  disabled?: boolean;
  autoComplete?: string;
}) {
  const [visible, setVisible] = useState(false);

  return (
    <label className={`field ${error ? "field--error" : ""}`}>
      <span className="field-label">
        {label}
        {required && <span className="field-required"> *</span>}
      </span>
      <span className="field-box">
        {icon}
        <input
          className="field-input"
          name={name}
          type={toggle && visible ? "text" : type}
          placeholder={placeholder}
          value={value}
          onChange={onChange}
          disabled={disabled}
          autoComplete={autoComplete}
        />
        {toggle && (
          <button
            type="button"
            className="field-toggle"
            aria-label={visible ? "Ẩn mật khẩu" : "Hiện mật khẩu"}
            onClick={() => setVisible((v) => !v)}
            disabled={disabled}
          >
            {visible ? <EyeOffIcon /> : <EyeIcon />}
          </button>
        )}
      </span>
      {error && <span className="field-error-msg">{error}</span>}
    </label>
  );
}

function CredentialsForm({
  role,
  onBack,
  onForgot,
  onSuccess,
  noticeMessage,
}: {
  role: Role;
  onBack: () => void;
  onForgot: () => void;
  onSuccess: (user: User) => void;
  noticeMessage?: string | null;
}) {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [errors, setErrors] = useState<{ username?: string; password?: string; general?: string }>({});
  const [isLoading, setIsLoading] = useState(false);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();

    const newErrors: { username?: string; password?: string; general?: string } = {};

    if (!username.trim()) {
      newErrors.username = "Vui lòng nhập tên đăng nhập hoặc mã số";
    }

    if (!password) {
      newErrors.password = "Vui lòng nhập mật khẩu";
    } else if (password.length < 6) {
      newErrors.password = "Mật khẩu phải có ít nhất 6 ký tự";
    }

    if (Object.keys(newErrors).length > 0) {
      setErrors(newErrors);
      return;
    }

    setErrors({});
    setIsLoading(true);

    try {
      const response = await authService.login({
        role,
        username: username.trim(),
        password,
      });

      if (response.success && response.data) {
        onSuccess(response.data);
      } else {
        setErrors({ general: response.message || "Đăng nhập thất bại. Vui lòng thử lại." });
      }
    } catch {
      setErrors({ general: "Đã xảy ra sự cố kết nối. Vui lòng thử lại sau." });
    } finally {
      setIsLoading(false);
    }
  };

  const handleFillDemo = () => {
    const creds = authService.getDemoCredentials(role);
    setUsername(creds.username);
    setPassword(creds.password);
    setErrors({});
  };

  return (
    <section className="login-card login-card--form">
      <BackButton label="Chọn vai trò khác" onClick={onBack} />
      <h1 className="form-title">{ROLE_TITLES[role]}</h1>

      {noticeMessage && (
        <div className="form-alert form-alert--success">{noticeMessage}</div>
      )}

      {errors.general && (
        <div className="form-alert form-alert--error">{errors.general}</div>
      )}

      <form className="login-form" onSubmit={handleSubmit}>
        <div className="field-list">
          <Field
            name="username"
            label={USERNAME_LABELS[role]}
            required
            icon={<UserIcon />}
            placeholder={USERNAME_PLACEHOLDERS[role]}
            value={username}
            onChange={(e) => {
              setUsername(e.target.value);
              if (errors.username) setErrors((prev) => ({ ...prev, username: undefined }));
            }}
            error={errors.username}
            disabled={isLoading}
            autoComplete="username"
          />
          <Field
            name="password"
            label="Mật khẩu"
            required
            icon={<LockIcon />}
            placeholder="Nhập mật khẩu"
            type="password"
            toggle
            value={password}
            onChange={(e) => {
              setPassword(e.target.value);
              if (errors.password) setErrors((prev) => ({ ...prev, password: undefined }));
            }}
            error={errors.password}
            disabled={isLoading}
            autoComplete="current-password"
          />
        </div>

        <button
          type="submit"
          className={`submit-button submit-button--${role}`}
          disabled={isLoading}
        >
          {isLoading ? (
            <span className="submit-button-content">
              <span className="submit-spinner" />
              Đang đăng nhập...
            </span>
          ) : (
            "Đăng nhập"
          )}
        </button>

        <button
          type="button"
          className="forgot-link"
          onClick={onForgot}
          disabled={isLoading}
        >
          Quên mật khẩu?
        </button>
      </form>

      <div className="demo-credentials-card">
        <div className="demo-credentials-header">
          <span>Tài khoản mẫu gợi ý:</span>
          <button type="button" className="demo-fill-btn" onClick={handleFillDemo}>
            Điền nhanh
          </button>
        </div>
        <div>
          Tài khoản: <strong>{authService.getDemoCredentials(role).username}</strong> | Mật khẩu: <strong>password123</strong>
        </div>
      </div>
    </section>
  );
}

function ForgotForm({
  role,
  onBack,
  onSubmit,
}: {
  role: Role;
  onBack: () => void;
  onSubmit: (data: { account: string; phone: string; demoOtp: string }) => void;
}) {
  const [account, setAccount] = useState("");
  const [phone, setPhone] = useState("");
  const [errors, setErrors] = useState<{ account?: string; phone?: string; general?: string }>({});
  const [isLoading, setIsLoading] = useState(false);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();

    const newErrors: { account?: string; phone?: string; general?: string } = {};

    if (!account.trim()) {
      newErrors.account = "Vui lòng nhập tên tài khoản hoặc email";
    }

    if (phone.trim() && !/^[0-9+]{9,15}$/.test(phone.trim())) {
      newErrors.phone = "Số điện thoại không đúng định dạng (VD: 0912345678)";
    }

    if (Object.keys(newErrors).length > 0) {
      setErrors(newErrors);
      return;
    }

    setErrors({});
    setIsLoading(true);

    try {
      const response = await authService.requestOtp({
        account: account.trim(),
        phone: phone.trim(),
      });

      if (response.success && response.data) {
        onSubmit({
          account: account.trim(),
          phone: phone.trim(),
          demoOtp: response.data.demoOtp,
        });
      } else {
        setErrors({ general: response.message || "Không thể gửi mã OTP. Vui lòng thử lại." });
      }
    } catch {
      setErrors({ general: "Đã xảy ra lỗi kết nối. Vui lòng thử lại sau." });
    } finally {
      setIsLoading(false);
    }
  };

  const handleFillDemo = () => {
    const creds = authService.getDemoCredentials(role);
    setAccount(creds.username);
    setPhone("0912345678");
    setErrors({});
  };

  return (
    <section className="login-card login-card--form">
      <BackButton label="Quay lại" onClick={onBack} />
      <h1 className="form-title">Quên mật khẩu</h1>

      {errors.general && (
        <div className="form-alert form-alert--error">{errors.general}</div>
      )}

      <form className="login-form" onSubmit={handleSubmit}>
        <div className="field-list">
          <Field
            name="account"
            label="Tên tài khoản hoặc Email"
            required
            icon={<UserIcon />}
            placeholder="Nhập tên tài khoản hoặc email"
            value={account}
            onChange={(e) => {
              setAccount(e.target.value);
              if (errors.account) setErrors((prev) => ({ ...prev, account: undefined }));
            }}
            error={errors.account}
            disabled={isLoading}
          />
          <Field
            name="phone"
            label="Số điện thoại nhận OTP"
            icon={<PhoneIcon />}
            placeholder="Nhập số điện thoại (tùy chọn)"
            type="tel"
            value={phone}
            onChange={(e) => {
              setPhone(e.target.value);
              if (errors.phone) setErrors((prev) => ({ ...prev, phone: undefined }));
            }}
            error={errors.phone}
            disabled={isLoading}
          />
        </div>

        <button
          type="submit"
          className="submit-button submit-button--forgot"
          disabled={isLoading}
        >
          {isLoading ? (
            <span className="submit-button-content">
              <span className="submit-spinner" />
              Đang gửi mã...
            </span>
          ) : (
            "Gửi mã OTP"
          )}
        </button>
      </form>

      <div className="demo-credentials-card">
        <div className="demo-credentials-header">
          <span>Gợi ý thử nghiệm:</span>
          <button type="button" className="demo-fill-btn" onClick={handleFillDemo}>
            Điền nhanh
          </button>
        </div>
        <div>Nhập tài khoản đã đăng ký để nhận mã OTP thử nghiệm.</div>
      </div>
    </section>
  );
}

function OtpForm({
  account,
  phone,
  demoOtp = "123456",
  onBack,
  onSubmit,
}: {
  account: string;
  phone: string;
  demoOtp?: string;
  onBack: () => void;
  onSubmit: (resetToken: string) => void;
}) {
  const [otp, setOtp] = useState<string[]>(["", "", "", "", "", ""]);
  const [error, setError] = useState<string>("");
  const [isLoading, setIsLoading] = useState(false);
  const [timer, setTimer] = useState(60);
  const inputRefs = useRef<(HTMLInputElement | null)[]>([]);

  useEffect(() => {
    inputRefs.current[0]?.focus();
  }, []);

  useEffect(() => {
    if (timer <= 0) return;
    const interval = setInterval(() => {
      setTimer((prev) => prev - 1);
    }, 1000);
    return () => clearInterval(interval);
  }, [timer]);

  const handleOtpChange = (index: number, value: string) => {
    setError("");
    const cleanVal = value.replace(/\D/g, "");

    if (cleanVal.length > 1) {
      const digits = cleanVal.slice(0, 6).split("");
      const nextOtp = [...otp];
      digits.forEach((d, i) => {
        if (i < 6) nextOtp[i] = d;
      });
      setOtp(nextOtp);
      const targetFocus = Math.min(digits.length, 5);
      inputRefs.current[targetFocus]?.focus();
      return;
    }

    const nextOtp = [...otp];
    nextOtp[index] = cleanVal;
    setOtp(nextOtp);

    if (cleanVal && index < 5) {
      inputRefs.current[index + 1]?.focus();
    }
  };

  const handleKeyDown = (index: number, e: KeyboardEvent<HTMLInputElement>) => {
    if (e.key === "Backspace") {
      if (!otp[index] && index > 0) {
        inputRefs.current[index - 1]?.focus();
      }
    } else if (e.key === "ArrowLeft" && index > 0) {
      inputRefs.current[index - 1]?.focus();
    } else if (e.key === "ArrowRight" && index < 5) {
      inputRefs.current[index + 1]?.focus();
    }
  };

  const handlePaste = (e: ClipboardEvent<HTMLInputElement>) => {
    e.preventDefault();
    const pasted = e.clipboardData.getData("text").trim();
    const digits = pasted.replace(/\D/g, "").slice(0, 6).split("");
    if (digits.length === 0) return;

    const nextOtp = [...otp];
    digits.forEach((d, i) => {
      if (i < 6) nextOtp[i] = d;
    });
    setOtp(nextOtp);
    const focusIdx = Math.min(digits.length, 5);
    inputRefs.current[focusIdx]?.focus();
  };

  const handleResend = async () => {
    if (timer > 0) return;
    setIsLoading(true);
    setError("");
    try {
      await authService.requestOtp({ account, phone });
      setTimer(60);
      setOtp(["", "", "", "", "", ""]);
      inputRefs.current[0]?.focus();
    } catch {
      setError("Không thể gửi lại mã OTP lúc này.");
    } finally {
      setIsLoading(false);
    }
  };

  const handleQuickFill = () => {
    const digits = (demoOtp || "123456").split("");
    setOtp(digits);
    setError("");
    inputRefs.current[5]?.focus();
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    const fullOtp = otp.join("");

    if (fullOtp.length !== 6) {
      setError("Vui lòng nhập đủ 6 chữ số mã xác thực");
      return;
    }

    setError("");
    setIsLoading(true);

    try {
      const response = await authService.verifyOtp({
        account,
        otp: fullOtp,
      });

      if (response.success && response.data) {
        onSubmit(response.data.resetToken);
      } else {
        setError(response.message || "Mã xác thực không chính xác");
      }
    } catch {
      setError("Đã xảy ra sự cố khi xác thực mã OTP.");
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <section className="login-card login-card--form">
      <BackButton label="Quay lại" onClick={onBack} />
      <h1 className="form-title">Nhập mã xác thực</h1>

      {error && <div className="form-alert form-alert--error">{error}</div>}

      <form className="login-form" onSubmit={handleSubmit}>
        <p className="otp-hint">
          Nhập mã OTP gồm 6 chữ số đã được gửi đến{" "}
          {phone ? <strong>{phone}</strong> : "số điện thoại của bạn"}.
        </p>

        <div className="otp-boxes" onPaste={handlePaste}>
          {Array.from({ length: 6 }, (_, i) => (
            <input
              key={i}
              ref={(el) => {
                inputRefs.current[i] = el;
              }}
              className={`otp-box ${error ? "otp-box--error" : ""}`}
              inputMode="numeric"
              maxLength={1}
              value={otp[i]}
              onChange={(e) => handleOtpChange(i, e.target.value)}
              onKeyDown={(e) => handleKeyDown(i, e)}
              aria-label={`Chữ số ${i + 1}`}
              disabled={isLoading}
            />
          ))}
        </div>

        <button
          type="submit"
          className="submit-button submit-button--forgot"
          disabled={isLoading}
        >
          {isLoading ? (
            <span className="submit-button-content">
              <span className="submit-spinner" />
              Đang xác thực...
            </span>
          ) : (
            "Xác thực"
          )}
        </button>

        <div className="otp-resend">
          {timer > 0 ? (
            <span>Gửi lại mã sau <strong>{timer}s</strong></span>
          ) : (
            <button
              type="button"
              className="otp-resend-btn"
              onClick={handleResend}
              disabled={isLoading}
            >
              Gửi lại mã OTP
            </button>
          )}
        </div>
      </form>

      <div className="otp-demo-badge">
        <span>Mã OTP thử nghiệm: <strong>{demoOtp}</strong></span>
        <button type="button" className="otp-quick-fill-btn" onClick={handleQuickFill}>
          Điền mã
        </button>
      </div>
    </section>
  );
}

function ResetForm({
  account,
  resetToken,
  onBack,
  onSuccess,
}: {
  account: string;
  resetToken: string;
  onBack: () => void;
  onSuccess: (message: string) => void;
}) {
  const [newPassword, setNewPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [errors, setErrors] = useState<{ newPassword?: string; confirmPassword?: string; general?: string }>({});
  const [isLoading, setIsLoading] = useState(false);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();

    const newErrors: { newPassword?: string; confirmPassword?: string; general?: string } = {};

    if (!newPassword) {
      newErrors.newPassword = "Vui lòng nhập mật khẩu mới";
    } else if (newPassword.length < 6) {
      newErrors.newPassword = "Mật khẩu mới phải có tối thiểu 6 ký tự";
    }

    if (!confirmPassword) {
      newErrors.confirmPassword = "Vui lòng nhập lại mật khẩu mới";
    } else if (confirmPassword !== newPassword) {
      newErrors.confirmPassword = "Mật khẩu xác nhận không khớp";
    }

    if (Object.keys(newErrors).length > 0) {
      setErrors(newErrors);
      return;
    }

    setErrors({});
    setIsLoading(true);

    try {
      const response = await authService.resetPassword({
        account,
        resetToken,
        newPassword,
      });

      if (response.success) {
        onSuccess(response.message || "Đặt lại mật khẩu thành công! Hãy đăng nhập lại.");
      } else {
        setErrors({ general: response.message || "Không thể đặt lại mật khẩu." });
      }
    } catch {
      setErrors({ general: "Đã xảy ra lỗi kết nối. Vui lòng thử lại sau." });
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <section className="login-card login-card--form">
      <BackButton label="Quay lại" onClick={onBack} />
      <h1 className="form-title">Tạo mật khẩu mới</h1>

      {errors.general && (
        <div className="form-alert form-alert--error">{errors.general}</div>
      )}

      <form className="login-form" onSubmit={handleSubmit}>
        <div className="field-list">
          <Field
            name="newPassword"
            label="Mật khẩu mới"
            required
            icon={<LockIcon />}
            placeholder="Tối thiểu 6 ký tự"
            type="password"
            toggle
            value={newPassword}
            onChange={(e) => {
              setNewPassword(e.target.value);
              if (errors.newPassword) setErrors((prev) => ({ ...prev, newPassword: undefined }));
            }}
            error={errors.newPassword}
            disabled={isLoading}
            autoComplete="new-password"
          />
          <Field
            name="confirmPassword"
            label="Xác nhận mật khẩu mới"
            required
            icon={<LockIcon />}
            placeholder="Nhập lại mật khẩu mới"
            type="password"
            toggle
            value={confirmPassword}
            onChange={(e) => {
              setConfirmPassword(e.target.value);
              if (errors.confirmPassword) setErrors((prev) => ({ ...prev, confirmPassword: undefined }));
            }}
            error={errors.confirmPassword}
            disabled={isLoading}
            autoComplete="new-password"
          />
        </div>

        <button
          type="submit"
          className="submit-button submit-button--forgot"
          disabled={isLoading}
        >
          {isLoading ? (
            <span className="submit-button-content">
              <span className="submit-spinner" />
              Đang xác nhận...
            </span>
          ) : (
            "Xác nhận"
          )}
        </button>
      </form>
    </section>
  );
}

function AuthenticatedCard({
  user,
  onLogout,
}: {
  user: User;
  onLogout: () => void;
}) {
  return (
    <section className="login-card login-card--success">
      <div className="success-icon-wrap">
        <CheckCircleIcon />
      </div>

      <h1 className="success-title">Đăng nhập thành công</h1>
      <span className={`success-badge success-badge--${user.role}`}>
        {user.roleTitle}
      </span>

      <div className="success-details">
        <div className="success-detail-row">
          <span className="success-detail-label">Họ và tên:</span>
          <span className="success-detail-value">{user.fullName}</span>
        </div>
        <div className="success-detail-row">
          <span className="success-detail-label">Mã định danh:</span>
          <span className="success-detail-value">{user.code}</span>
        </div>
        <div className="success-detail-row">
          <span className="success-detail-label">Email:</span>
          <span className="success-detail-value">{user.email}</span>
        </div>
        <div className="success-detail-row">
          <span className="success-detail-label">Đơn vị / Lớp:</span>
          <span className="success-detail-value">{user.department}</span>
        </div>
        {user.lastLogin && (
          <div className="success-detail-row">
            <span className="success-detail-label">Giờ đăng nhập:</span>
            <span className="success-detail-value">{user.lastLogin}</span>
          </div>
        )}
      </div>

      <button type="button" className="logout-button" onClick={onLogout}>
        <LogoutIcon />
        Đăng xuất khỏi hệ thống
      </button>
    </section>
  );
}

export function LoginPage() {
  const [step, setStep] = useState<Step>("roles");
  const [role, setRole] = useState<Role>("admin");
  const [currentUser, setCurrentUser] = useState<User | null>(null);
  const [recoveryData, setRecoveryData] = useState<{
    account: string;
    phone: string;
    demoOtp: string;
    resetToken?: string;
  }>({
    account: "",
    phone: "",
    demoOtp: "123456",
  });
  const [noticeMessage, setNoticeMessage] = useState<string | null>(null);

  const pickRole = (next: Role) => {
    setRole(next);
    setStep(next);
    setNoticeMessage(null);
  };

  const handleLoginSuccess = (user: User) => {
    setCurrentUser(user);
    setStep("authenticated");
    setNoticeMessage(null);
  };

  const handleLogout = async () => {
    await authService.logout();
    setCurrentUser(null);
    setStep("roles");
    setNoticeMessage(null);
  };

  return (
    <div className="login-page">
      <Backdrop step={step} role={role} />
      <Brand />
      <main className="login-main">
        {step === "roles" && <RoleSelect onSelect={pickRole} />}

        {(step === "admin" || step === "student" || step === "teacher") && (
          <CredentialsForm
            role={role}
            noticeMessage={noticeMessage}
            onBack={() => {
              setStep("roles");
              setNoticeMessage(null);
            }}
            onForgot={() => {
              setStep("forgot");
              setNoticeMessage(null);
            }}
            onSuccess={handleLoginSuccess}
          />
        )}

        {step === "forgot" && (
          <ForgotForm
            role={role}
            onBack={() => setStep(role)}
            onSubmit={(data) => {
              setRecoveryData(data);
              setStep("otp");
            }}
          />
        )}

        {step === "otp" && (
          <OtpForm
            account={recoveryData.account}
            phone={recoveryData.phone}
            demoOtp={recoveryData.demoOtp}
            onBack={() => setStep("forgot")}
            onSubmit={(resetToken) => {
              setRecoveryData((prev) => ({ ...prev, resetToken }));
              setStep("reset");
            }}
          />
        )}

        {step === "reset" && (
          <ResetForm
            account={recoveryData.account}
            resetToken={recoveryData.resetToken || ""}
            onBack={() => setStep("otp")}
            onSuccess={(message) => {
              setNoticeMessage(message);
              setStep(role);
            }}
          />
        )}

        {step === "authenticated" && currentUser && (
          <AuthenticatedCard user={currentUser} onLogout={handleLogout} />
        )}
      </main>
    </div>
  );
}
