import { useState } from "react";
import type { FormEvent } from "react";
import { authApi } from "@/api/auth.api";
import { errorMessage } from "@/lib/errors";
import { roleLabelVi } from "@/lib/roles";
import type { Role, User } from "@/types";
import { BackButton, LoginField } from "./LoginBackdrop";
import { GoogleIcon, LockIcon, UserIcon } from "./login-icons";

export function CredentialsStep({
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
  const [googleMode, setGoogleMode] = useState(false);
  const [googleEmail, setGoogleEmail] = useState("");
  const [errors, setErrors] = useState<{
    username?: string;
    password?: string;
    googleEmail?: string;
    general?: string;
  }>({});
  const [isLoading, setIsLoading] = useState(false);
  const [isGoogleLoading, setIsGoogleLoading] = useState(false);

  const verifySelectedRole = async (user: User) => {
    if (user.role !== role) {
      await authApi.logout().catch(() => undefined);
      setErrors({
        general: `Tài khoản này thuộc vai trò "${roleLabelVi(user.role)}", không khớp với cổng "${roleLabelVi(role)}" đã chọn. Vui lòng quay lại chọn đúng vai trò.`,
      });
      return false;
    }
    return true;
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    const newErrors: typeof errors = {};
    if (!username.trim()) newErrors.username = "Vui lòng nhập tên đăng nhập hoặc mã số";
    if (!password) newErrors.password = "Vui lòng nhập mật khẩu";
    else if (password.length < 6) newErrors.password = "Mật khẩu phải có ít nhất 6 ký tự";

    if (Object.keys(newErrors).length > 0) {
      setErrors(newErrors);
      return;
    }

    setErrors({});
    setIsLoading(true);
    try {
      const res = await authApi.login({ role, username: username.trim(), password });
      if (await verifySelectedRole(res.user)) {
        onSuccess(res.user);
      }
    } catch (err) {
      setErrors({ general: errorMessage(err) });
    } finally {
      setIsLoading(false);
    }
  };

  const handleGoogleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    const trimmed = googleEmail.trim().toLowerCase();
    if (trimmed && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(trimmed)) {
      setErrors({ googleEmail: "Email Google không đúng định dạng." });
      return;
    }
    setErrors({});
    setIsGoogleLoading(true);
    try {
      const res = await authApi.loginWithGoogle(role, trimmed || undefined);
      if (await verifySelectedRole(res.user)) {
        onSuccess(res.user);
      }
    } catch (err) {
      setErrors({ general: errorMessage(err) });
    } finally {
      setIsGoogleLoading(false);
    }
  };

  const googlePlaceholder =
    role === "student"
      ? "vd: nam.lv@vju.edu.vn hoặc @st.vju.ac.vn"
      : role === "teacher"
        ? "vd: huong.tt@vju.edu.vn"
        : "vd: admin@vju.edu.vn";

  return (
    <section className="login-card login-card--form">
      <BackButton
        label={googleMode ? "Quay lại đăng nhập thường" : "Chọn vai trò khác"}
        onClick={() => {
          if (googleMode) {
            setGoogleMode(false);
            setErrors({});
          } else {
            onBack();
          }
        }}
      />
      <h1 className="form-title">
        {role === "student" ? (
          <>
            Đăng nhập <span className="role-accent--student">Sinh viên</span>
          </>
        ) : role === "teacher" ? (
          <>
            Đăng nhập <span className="role-accent--teacher">Giảng viên</span>
          </>
        ) : (
          "Đăng nhập Quản trị viên"
        )}
      </h1>
      <p className="form-subtitle">
        {googleMode
          ? "Xác thực tài khoản Google Workspace thuộc VJU"
          : role === "student"
            ? "Nhập tên đăng nhập hoặc email @st.vju.ac.vn"
            : "Nhập tên đăng nhập hoặc email @vju.edu.vn"}
      </p>

      {noticeMessage && <div className="form-alert form-alert--success">{noticeMessage}</div>}
      {errors.general && <div className="form-alert form-alert--error">{errors.general}</div>}

      {googleMode ? (
        <form className="login-form" onSubmit={handleGoogleSubmit} noValidate>
          <div className="field-list">
            <LoginField
              name="googleEmail"
              label="Email Google VJU"
              icon={<UserIcon />}
              placeholder={googlePlaceholder}
              type="email"
              value={googleEmail}
              onChange={(e) => {
                setGoogleEmail(e.target.value);
                if (errors.googleEmail) setErrors((p) => ({ ...p, googleEmail: undefined }));
              }}
              error={errors.googleEmail}
              disabled={isGoogleLoading}
              autoComplete="email"
            />
          </div>

          <button
            type="submit"
            className="google-login-btn google-btn-full"
            disabled={isGoogleLoading}
          >
            <GoogleIcon />
            {isGoogleLoading ? "Đang xác thực Google..." : "Tiếp tục với Google"}
          </button>
        </form>
      ) : (
        <form className="login-form" onSubmit={handleSubmit} noValidate>
          <div className="field-list">
            <LoginField
              name="username"
              label="Tên đăng nhập"
              required
              icon={<UserIcon />}
              placeholder="Nhập tên đăng nhập"
              value={username}
              onChange={(e) => {
                setUsername(e.target.value);
                if (errors.username) setErrors((p) => ({ ...p, username: undefined }));
              }}
              error={errors.username}
              disabled={isLoading || isGoogleLoading}
              autoComplete="username"
            />
            <LoginField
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
                if (errors.password) setErrors((p) => ({ ...p, password: undefined }));
              }}
              error={errors.password}
              disabled={isLoading || isGoogleLoading}
              autoComplete="current-password"
            />
          </div>

          <button
            type="submit"
            className={`submit-button submit-button--${role}`}
            disabled={isLoading || isGoogleLoading}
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

          <div className="login-divider">
            <span>Hoặc</span>
          </div>

          <button
            type="button"
            className="google-login-btn"
            onClick={() => {
              setErrors({});
              setGoogleMode(true);
            }}
            disabled={isLoading || isGoogleLoading}
          >
            <GoogleIcon />
            Tài khoản Google (@vju.edu.vn)
          </button>

          <button
            type="button"
            className="forgot-link"
            onClick={onForgot}
            disabled={isLoading || isGoogleLoading}
          >
            Quên mật khẩu?
          </button>
        </form>
      )}
    </section>
  );
}
