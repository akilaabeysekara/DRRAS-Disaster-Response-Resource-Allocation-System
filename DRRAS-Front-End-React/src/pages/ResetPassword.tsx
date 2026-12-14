import { useEffect, useState, type FormEvent } from "react";
import { Link } from "react-router-dom";
import BrandMark from "../components/layout_set/BrandMark";
import { buttonClass, Field, inputClass, quietButtonClass } from "../components/ui/FormBits";
import { useAnnounce } from "../lib/alerts";
import { ApiError, api } from "../lib/api";
import { PASSWORD_POLICY } from "../lib/passwordPolicy";
import { resetPasswordError, resetTokenFromSearch } from "../lib/passwordReset";

export default function ResetPassword() {
  const [token] = useState(() => resetTokenFromSearch(window.location.search));
  const [password, setPassword] = useState("");
  const [confirm, setConfirm] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirm, setShowConfirm] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [pending, setPending] = useState(false);
  useAnnounce(error, success);

  useEffect(() => {
    const meta = document.createElement("meta");
    meta.name = "referrer";
    meta.content = "no-referrer";
    document.head.appendChild(meta);
    return () => meta.remove();
  }, []);

  useEffect(() => {
    if (success) {
      window.history.replaceState(window.history.state, "", "/reset-password");
    }
  }, [success]);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setError("");
    const validation = resetPasswordError(password, confirm);
    if (validation) {
      setError(validation);
      return;
    }
    setPending(true);
    try {
      await api("/api/v1/auth/reset-password", {
        method: "POST",
        body: JSON.stringify({
          token,
          newPassword: password,
          confirmPassword: confirm,
        }),
      });
      setSuccess("Your password has been reset. Sign in with the new password.");
      setPassword("");
      setConfirm("");
    } catch (reason) {
      setError(reason instanceof ApiError || reason instanceof Error ? reason.message : "The password could not be reset.");
    } finally {
      setPending(false);
    }
  }

  return (
    <main className="flex flex-1 items-center justify-center px-4 py-10">
      <form onSubmit={onSubmit} className="w-full max-w-md space-y-4 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900 sm:p-8" noValidate>
        <div className="flex items-center gap-3">
          <BrandMark className="h-12 w-10" />
          <div>
            <h1 className="text-2xl font-semibold tracking-tight text-slate-900 dark:text-white">Reset password</h1>
            <p className="mt-1 text-sm leading-6 text-slate-500">Choose a new password for your DRRAS account.</p>
          </div>
        </div>

        {!token && (
          <div className="space-y-3 rounded-lg border border-amber-200 bg-amber-50 px-3 py-3 text-sm text-amber-900 dark:border-amber-900 dark:bg-amber-950/40 dark:text-amber-100" role="alert">
            <p>This reset link is missing or incomplete. Request another reset link and open the newest email.</p>
            <Link to="/forgot-password" className="font-medium text-sky-800 underline-offset-2 hover:underline dark:text-sky-300">Request another reset link</Link>
          </div>
        )}

        {token && !success && (
          <>
            <p className="text-xs leading-5 text-slate-500">{PASSWORD_POLICY}</p>
            <Field label="New password">
              <div className="relative">
                <input
                  type={showPassword ? "text" : "password"}
                  autoComplete="new-password"
                  className={`${inputClass} pr-16`}
                  value={password}
                  onChange={(event) => setPassword(event.target.value)}
                  required
                />
                <button
                  type="button"
                  className="absolute right-2 top-1/2 -translate-y-1/2 rounded px-2 py-1 text-xs font-medium text-slate-600 hover:text-slate-900 dark:text-slate-300 dark:hover:text-white"
                  aria-label={showPassword ? "Hide new password" : "Show new password"}
                  onClick={() => setShowPassword((current) => !current)}
                >
                  {showPassword ? "Hide" : "Show"}
                </button>
              </div>
            </Field>
            <Field label="Confirm password">
              <div className="relative">
                <input
                  type={showConfirm ? "text" : "password"}
                  autoComplete="new-password"
                  className={`${inputClass} pr-16`}
                  value={confirm}
                  onChange={(event) => setConfirm(event.target.value)}
                  required
                />
                <button
                  type="button"
                  className="absolute right-2 top-1/2 -translate-y-1/2 rounded px-2 py-1 text-xs font-medium text-slate-600 hover:text-slate-900 dark:text-slate-300 dark:hover:text-white"
                  aria-label={showConfirm ? "Hide confirm password" : "Show confirm password"}
                  onClick={() => setShowConfirm((current) => !current)}
                >
                  {showConfirm ? "Hide" : "Show"}
                </button>
              </div>
            </Field>
          </>
        )}

        {success && <p className="rounded-lg border border-emerald-200 bg-emerald-50 px-3 py-2 text-sm text-emerald-800 dark:border-emerald-900 dark:bg-emerald-950/40 dark:text-emerald-200">{success}</p>}
        {error && (
          <div className="space-y-2 rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700 dark:border-red-900 dark:bg-red-950/40 dark:text-red-300" role="alert">
            <p>{error}</p>
            <Link to="/forgot-password" className="font-medium text-sky-800 underline-offset-2 hover:underline dark:text-sky-300">Request another reset link</Link>
          </div>
        )}

        {token && !success && (
          <button className={`${buttonClass} w-full`} type="submit" disabled={pending}>
            {pending ? "Please wait…" : "Reset Password"}
          </button>
        )}
        <p className="text-center text-sm">
          <Link to="/login" className={`${quietButtonClass} w-full`}>Back to Login</Link>
        </p>
      </form>
    </main>
  );
}
