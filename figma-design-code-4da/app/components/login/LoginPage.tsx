import { useState } from "react";
import { DashboardPage } from "@/components/dashboard/DashboardPage";
import { useSession } from "@/hooks/useSession";
import type { Role, User } from "@/types";
import "../../styles/pages/login.css";
import { CredentialsStep } from "./CredentialsStep";
import { LoginBackdrop, LoginBrand, RoleSelectStep } from "./LoginBackdrop";
import type { LoginStep } from "./login-constants";
import { ForgotStep, OtpStep, ResetStep } from "./RecoverySteps";

export function LoginPage() {
  const { user: sessionUser, setSessionUser, logout } = useSession();
  const [step, setStep] = useState<LoginStep>("roles");
  const [role, setRole] = useState<Role>("admin");
  const [noticeMessage, setNoticeMessage] = useState<string | null>(null);
  const [recoveryData, setRecoveryData] = useState<{
    account: string;
    phone: string;
    demoOtp: string;
    resetToken?: string;
  }>({ account: "", phone: "", demoOtp: "" });

  const handleLoginSuccess = async (nextUser: User) => {
    setRole(nextUser.role);
    setNoticeMessage(null);
    await setSessionUser(nextUser);
  };

  const handleLogout = async () => {
    await logout();
    setStep("roles");
    setNoticeMessage(null);
  };

  if (sessionUser) {
    return <DashboardPage user={sessionUser} onLogout={handleLogout} />;
  }

  return (
    <div className="login-page">
      <LoginBackdrop step={step} />
      <LoginBrand />
      <main className="login-main">
        {step === "roles" && (
          <RoleSelectStep
            onSelect={(next) => {
              setRole(next);
              setStep(next);
              setNoticeMessage(null);
            }}
          />
        )}

        {(step === "admin" || step === "student" || step === "teacher") && (
          <CredentialsStep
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
          <ForgotStep
            onBack={() => setStep(role)}
            onSubmit={(data) => {
              setRecoveryData(data);
              setStep("otp");
            }}
          />
        )}

        {step === "otp" && (
          <OtpStep
            account={recoveryData.account}
            phone={recoveryData.phone}
            demoOtp={recoveryData.demoOtp}
            onBack={() => setStep("forgot")}
            onSubmit={(resetToken) => {
              setRecoveryData((p) => ({ ...p, resetToken }));
              setStep("reset");
            }}
          />
        )}

        {step === "reset" && (
          <ResetStep
            account={recoveryData.account}
            resetToken={recoveryData.resetToken || ""}
            onBack={() => setStep("otp")}
            onSuccess={(msg) => {
              setNoticeMessage(msg);
              setStep(role);
            }}
          />
        )}
      </main>
    </div>
  );
}
