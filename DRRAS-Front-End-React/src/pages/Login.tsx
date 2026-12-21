import { useState, type FormEvent } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { useAnnounce } from "../lib/alerts";
import { useAuth } from "../context/AuthContext";
import { PASSWORD_POLICY } from "../lib/passwordPolicy";
import { safeInternalPath } from "../lib/returnPath";
import { buttonClass, Field, inputClass, quietButtonClass } from "../components/ui/FormBits";
import { PasswordInput } from "../components/ui/PasswordInput";
import BrandMark from "../components/layout_set/BrandMark";

export default function Login() {
  const { login, register } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const reason = (location.state as { reason?: string } | null)?.reason;
  const requestedMode = (location.state as { mode?: "login" | "register" } | null)?.mode;
  const returnTo = safeInternalPath((location.state as { from?: string } | null)?.from);
  const [mode, setMode] = useState<"login" | "register">(requestedMode === "register" ? "register" : "login");
  const [error, setError] = useState("");
  const [pending, setPending] = useState(false);
  useAnnounce(error || reason || "");
  const [form, setForm] = useState({
    username: "",
    email: "",
    password: "",
    phone: "",
  });

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setError("");
    setPending(true);
    try {
      if (mode === "login") {
        await login(form.email, form.password);
      } else {
        await register(form);
      }
      navigate(returnTo ?? "/dashboard");
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Sign-in failed");
    } finally {
      setPending(false);
    }
  }

  return (
    <main className="flex flex-1 items-center justify-center px-4 py-10">
      <form onSubmit={onSubmit} className="w-full max-w-md space-y-4 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900 sm:p-8">
        <div className="flex items-center gap-3">
          <BrandMark className="h-12 w-12" />
          <div>
            <h1 className="text-2xl font-semibold tracking-tight text-slate-900 dark:text-white">DRRAS</h1>
            <p className="mt-1 text-sm leading-6 text-slate-500">
              {mode === "login" ? "Sign in to continue." : "Create a public account. It cannot approve aid or allocate resources."}
            </p>
          </div>
        </div>
        {mode === "register" && (
          <Field label="Username">
            <input className={inputClass} value={form.username} onChange={(event) => setForm({ ...form, username: event.target.value })} required />
          </Field>
        )}
        <Field label="Email">
          <input type="email" className={inputClass} value={form.email} onChange={(event) => setForm({ ...form, email: event.target.value })} required />
        </Field>
        <Field label="Password">
          <PasswordInput autoComplete={mode === "login" ? "current-password" : "new-password"} value={form.password} onChange={(event) => setForm({ ...form, password: event.target.value })} required />
        </Field>
        {mode === "login" && (
          <p className="-mt-2 text-right text-sm">
            <Link to="/forgot-password" className="font-medium text-sky-800 underline-offset-2 hover:underline dark:text-sky-300">Forgot Password?</Link>
          </p>
        )}
        {mode === "register" && (
          <>
            <p className="text-xs leading-5 text-slate-500">{PASSWORD_POLICY}</p>
            <Field label="Phone">
              <input className={inputClass} value={form.phone} onChange={(event) => setForm({ ...form, phone: event.target.value })} placeholder="0771234567" required />
            </Field>
          </>
        )}
        {reason && !error && <p className="rounded-lg border border-amber-200 bg-amber-50 px-3 py-2 text-sm text-amber-800 dark:border-amber-900 dark:bg-amber-950/40 dark:text-amber-200">{reason}</p>}
        {error && <p className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700 dark:border-red-900 dark:bg-red-950/40 dark:text-red-300">{error}</p>}
        <button className={`${buttonClass} w-full`} type="submit" disabled={pending}>
          {pending ? "Please wait…" : mode === "login" ? "Sign in" : "Create account"}
        </button>
        <button
          type="button"
          className={`${quietButtonClass} w-full`}
          onClick={() => setMode(mode === "login" ? "register" : "login")}
        >
          {mode === "login" ? "Need a public account?" : "Already registered?"}
        </button>
        <p className="text-center text-sm">
          <Link to="/dashboard" className="text-slate-500 underline-offset-2 hover:text-slate-800 hover:underline dark:hover:text-slate-200">Continue to the public dashboard</Link>
        </p>
      </form>
    </main>
  );
}
