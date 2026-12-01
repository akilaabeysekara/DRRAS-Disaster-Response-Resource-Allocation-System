import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { PASSWORD_POLICY } from "../lib/passwordPolicy";
import { buttonClass, Field, inputClass } from "../components/ui/FormBits";

export default function Login() {
  const { login, register } = useAuth();
  const navigate = useNavigate();
  const [mode, setMode] = useState<"login" | "register">("login");
  const [error, setError] = useState("");
  const [pending, setPending] = useState(false);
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
      navigate("/dashboard");
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Sign-in failed");
    } finally {
      setPending(false);
    }
  }

  return (
    <main className="mx-auto flex min-h-screen max-w-md items-center px-4">
      <form onSubmit={onSubmit} className="w-full space-y-4 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm dark:border-slate-800 dark:bg-slate-900">
        <div>
          <h1 className="text-2xl font-bold text-slate-900 dark:text-white">DRRAS</h1>
          <p className="mt-1 text-sm text-slate-500">
            {mode === "login" ? "Sign in to continue." : "Create a public account. It cannot approve aid or allocate resources."}
          </p>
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
          <input type="password" className={inputClass} value={form.password} onChange={(event) => setForm({ ...form, password: event.target.value })} required />
        </Field>
        {mode === "register" && (
          <>
            <p className="text-xs text-slate-500">{PASSWORD_POLICY}</p>
            <Field label="Phone">
              <input className={inputClass} value={form.phone} onChange={(event) => setForm({ ...form, phone: event.target.value })} placeholder="0771234567" required />
            </Field>
          </>
        )}
        {error && <p className="text-sm text-red-600">{error}</p>}
        <button className={buttonClass} type="submit" disabled={pending}>
          {pending ? "Please wait…" : mode === "login" ? "Sign in" : "Create account"}
        </button>
        <button
          type="button"
          className="text-sm text-emerald-700 dark:text-emerald-400"
          onClick={() => setMode(mode === "login" ? "register" : "login")}
        >
          {mode === "login" ? "Need a public account?" : "Already registered?"}
        </button>
        <p className="text-sm">
          <Link to="/dashboard" className="text-slate-500">Continue to the public dashboard</Link>
        </p>
      </form>
    </main>
  );
}
