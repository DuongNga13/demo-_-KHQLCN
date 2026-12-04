import { useState } from "react";
import type { ChangeEvent, ReactNode } from "react";
import type { Role } from "@/types";
import {
  AdminIcon,
  BackArrowIcon,
  EyeIcon,
  EyeOffIcon,
  RoleArrowIcon,
  StudentIcon,
  TeacherIcon,
} from "./login-icons";
import { LOGIN_LOGO, LOGIN_SCENE, type LoginStep } from "./login-constants";

function sceneFor(step: LoginStep) {
  if (step === "teacher") {
    return { hills: LOGIN_SCENE.hillsRoles, reeds: LOGIN_SCENE.reedsTeacher };
  }
  if (step === "forgot" || step === "otp" || step === "reset") {
    return { hills: LOGIN_SCENE.hillsRoles, reeds: LOGIN_SCENE.reedsRecovery };
  }
  return { hills: LOGIN_SCENE.hillsRoles, reeds: LOGIN_SCENE.reeds };
}

export function LoginBackdrop({ step }: { step: LoginStep }) {
  const { hills, reeds } = sceneFor(step);
  return (
    <div className="login-backdrop" aria-hidden="true">
      <div className="login-backdrop-cover">
        <div className="login-scene">
          <img className="scene-img scene-ground" src={LOGIN_SCENE.ground} alt="" />
          <img className="scene-img scene-pond" src={LOGIN_SCENE.pond} alt="" />
          <img className="scene-img scene-fish" src={LOGIN_SCENE.fish} alt="" />
          <img className="scene-img scene-reeds" src={reeds} alt="" />
          <img className="scene-img scene-branch" src={LOGIN_SCENE.branch} alt="" />
          <img className="scene-img scene-hills" src={hills} alt="" />
          <img className="scene-img scene-bloom" src={LOGIN_SCENE.bloom} alt="" />
          <img className="scene-img scene-stem" src={LOGIN_SCENE.stem} alt="" />
        </div>
      </div>
    </div>
  );
}

export function LoginBrand() {
  return (
    <header className="login-brand">
      <img className="brand-logo" src={LOGIN_LOGO} alt="" />
      <div className="brand-text">
        <span className="brand-school">TRƯỜNG ĐẠI HỌC VIỆT NHẬT</span>
        <span className="brand-system">QUẢN LÝ KHOA HỌC CÔNG NGHỆ</span>
      </div>
    </header>
  );
}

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
    desc: "Quản trị tài khoản, phân quyền và phê duyệt hồ sơ khoa học công nghệ toàn trường",
    tag: "Quản trị & phê duyệt hồ sơ",
    icon: <AdminIcon />,
  },
  {
    id: "student",
    name: "Sinh viên",
    desc: "Tra cứu công bố khoa học, đề tài nghiên cứu sinh viên và hội thảo khoa học",
    tag: "Tra cứu & theo dõi nghiên cứu",
    icon: <StudentIcon />,
  },
  {
    id: "teacher",
    name: "Giảng viên",
    desc: "Quản lý công bố, đề tài nghiên cứu, hướng dẫn luận văn và hồ sơ khoa học cá nhân",
    tag: "Nghiên cứu & hướng dẫn",
    icon: <TeacherIcon />,
  },
];

export function RoleSelectStep({ onSelect }: { onSelect: (role: Role) => void }) {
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
              <span className="role-arrow role-arrow-colored">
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

export function BackButton({ label, onClick }: { label: string; onClick: () => void }) {
  return (
    <button type="button" className="back-link" onClick={onClick}>
      <BackArrowIcon />
      {label}
    </button>
  );
}

export function LoginField({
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
