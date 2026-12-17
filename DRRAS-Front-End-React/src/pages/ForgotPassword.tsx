import { useState, type FormEvent } from "react";
import { Link } from "react-router-dom";
import BrandMark from "../components/layout_set/BrandMark";
import { buttonClass, Field, inputClass, quietButtonClass } from "../components/ui/FormBits";
import { useAnnounce } from "../lib/alerts";
import { ApiError, api } from "../lib/api";
import { forgotPasswordError, PASSWORD_RESET_ACCEPTED } from "../lib/passwordReset";

export default function ForgotPassword() {
  const [email, setEmail] = useState("");
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [pending, setPending] = useState(false);
  useAnnounce(error, success);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setError("");
    setSuccess("");
    const address = email.trim();
    const validation = forgotPasswordError(address);
    if (validation) {
      setError(validation);
      return;
    }
    setPending(true);
    try {
      await api("/api/v1/auth/forgot-password", {
        method: "POST",
        body: JSON.stringify({ email: address }),
      });
      setSuccess(PASSWORD_RESET_ACCEPTED);
    } catch (reason) {
      setError(reason instanceof ApiError || reason instanceof Error ? reason.message : "The reset link could not be requested.");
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
            <h1 className="text-2xl font-semibold tracking-tight text-slate-900 dark:text-white">Forgot Password?</h1>
            <p className="mt-1 text-sm leading-6 text-slate-500">
              Enter the email address on your DRRAS account. If it is registered, we will send a link to choose a new password. The link expires in 20 minutes.
            </p>
          </div>
        </div>
        <Field label="Email">
          <input
            type="email"
            autoComplete="email"
            className={inputClass}
            value={email}
            onChange={(event) => setEmail(event.target.value)}
            required
          />
        </Field>
        {success && <p className="rounded-lg border border-emerald-200 bg-emerald-50 px-3 py-2 text-sm text-emerald-800 dark:border-emerald-900 dark:bg-emerald-950/40 dark:text-emerald-200">{success}</p>}
        {error && <p className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700 dark:border-red-900 dark:bg-red-950/40 dark:text-red-300" role="alert">{error}</p>}
        <button className={`${buttonClass} w-full`} type="submit" disabled={pending}>
          {pending ? "Please wait…" : "Send Reset Link"}
        </button>
        <p className="text-center text-sm">
          <Link to="/login" className={`${quietButtonClass} w-full`}>Back to Login</Link>
        </p>
      </form>
    </main>
  );
}
