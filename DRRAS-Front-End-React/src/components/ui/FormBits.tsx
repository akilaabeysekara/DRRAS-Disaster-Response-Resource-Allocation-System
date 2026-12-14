import type { ReactNode } from "react";
import { useAnnounce } from "../../lib/alerts";
import { label } from "../../lib/catalog";
import { orderChoices, orderRecordRows } from "../../lib/urgency";

const focusRing =
  "focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-sky-600";

const controlBase =
  "inline-flex h-10 items-center justify-center gap-2 rounded-lg px-4 text-sm font-medium transition disabled:cursor-not-allowed disabled:opacity-50";

export const inputClass =
  "h-10 w-full rounded-lg border border-slate-300 bg-white px-3 text-sm text-slate-800 outline-none transition placeholder:text-slate-400 focus:border-sky-600 focus:ring-2 focus:ring-sky-600/20 disabled:cursor-not-allowed disabled:bg-slate-100 dark:border-slate-700 dark:bg-slate-950 dark:text-slate-100 dark:placeholder:text-slate-500 dark:focus:border-sky-400 dark:disabled:bg-slate-900";

export const textareaClass =
  "min-h-24 w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm leading-6 text-slate-800 outline-none transition placeholder:text-slate-400 focus:border-sky-600 focus:ring-2 focus:ring-sky-600/20 disabled:cursor-not-allowed disabled:bg-slate-100 dark:border-slate-700 dark:bg-slate-950 dark:text-slate-100 dark:placeholder:text-slate-500 dark:focus:border-sky-400 dark:disabled:bg-slate-900";

export const buttonClass =
  `${controlBase} bg-emerald-600 text-white shadow-sm hover:bg-emerald-500 ${focusRing}`;

export const quietButtonClass =
  `${controlBase} border border-slate-300 bg-white text-slate-700 hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-200 dark:hover:bg-slate-800 ${focusRing}`;

export const dangerButtonClass =
  `${controlBase} border border-red-200 bg-white text-red-700 hover:bg-red-50 dark:border-red-900 dark:bg-slate-900 dark:text-red-300 dark:hover:bg-red-950 ${focusRing}`;

/** Equal width so action buttons in a list share vertical edges. */
export const actionSlotClass = "w-44 shrink-0 whitespace-nowrap";

export function ActionRow({
  label: rowLabel,
  detail,
  children,
  className = "",
}: {
  label: ReactNode;
  detail?: ReactNode;
  children?: ReactNode;
  className?: string;
}) {
  const labelTitle = typeof rowLabel === "string" ? rowLabel : undefined;
  const detailTitle = typeof detail === "string" ? detail : undefined;
  return (
    <div className={`grid items-center gap-x-3 gap-y-2 sm:grid-cols-[13rem_8.5rem_minmax(0,1fr)] ${className}`}>
      <span className="min-w-0 truncate text-sm text-slate-700 dark:text-slate-200" title={labelTitle}>{rowLabel}</span>
      <span className="min-w-0 truncate text-sm text-slate-500 dark:text-slate-400" title={detailTitle}>{detail}</span>
      <div className="flex flex-wrap items-center gap-2 [&_button]:w-44 [&_button]:shrink-0 [&_button]:whitespace-nowrap [&_select]:w-44 [&_select]:shrink-0">
        {children}
      </div>
    </div>
  );
}

export function tabClass(active: boolean): string {
  return active
    ? `${controlBase} bg-[#0c2744] text-white shadow-sm dark:bg-sky-800`
    : `${controlBase} border border-slate-300 bg-white text-slate-700 hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-200 dark:hover:bg-slate-800 ${focusRing}`;
}

export function SectionTabs<T extends string>({
  label,
  tabs,
  value,
  onChange,
}: {
  label: string;
  tabs: readonly { id: T; label: string }[];
  value: T;
  onChange: (id: T) => void;
}) {
  return (
    <div className="flex flex-wrap gap-2" role="tablist" aria-label={label}>
      {tabs.map((item) => (
        <button
          key={item.id}
          type="button"
          role="tab"
          aria-selected={value === item.id}
          className={tabClass(value === item.id)}
          onClick={() => onChange(item.id)}
        >
          {item.label}
        </button>
      ))}
    </div>
  );
}

export function AsyncNotice({
  loading,
  error,
  empty,
  emptyText,
  onRetry,
  children,
}: {
  loading: boolean;
  error: string;
  empty: boolean;
  emptyText: string;
  onRetry?: () => void;
  children: ReactNode;
}) {
  useAnnounce(error);
  if (loading) {
    return (
      <div className="flex items-center gap-3 rounded-xl border border-slate-200 bg-slate-50 px-4 py-3 text-sm text-slate-500 dark:border-slate-800 dark:bg-slate-950/50 dark:text-slate-400" role="status">
        <span className="h-4 w-4 animate-spin rounded-full border-2 border-slate-300 border-t-sky-600 dark:border-slate-600" aria-hidden="true" />
        Loading records…
      </div>
    );
  }
  if (error) {
    return (
      <div className="space-y-3 rounded-xl border border-red-200 bg-red-50 px-4 py-3 dark:border-red-900 dark:bg-red-950/40">
        <p className="text-sm text-red-700 dark:text-red-300">{error}</p>
        {onRetry && (
          <button type="button" className={quietButtonClass} onClick={onRetry}>Try again</button>
        )}
      </div>
    );
  }
  if (empty) {
    return (
      <div className="rounded-xl border border-dashed border-slate-300 bg-slate-50 px-4 py-8 text-center dark:border-slate-700 dark:bg-slate-950/40">
        <p className="text-sm font-medium text-slate-700 dark:text-slate-200">{emptyText}</p>
      </div>
    );
  }
  return <>{children}</>;
}

export function Feedback({ message, error }: { message: string; error: string }) {
  useAnnounce(error, message);
  return (
    <>
      {error && <p className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700 dark:border-red-900 dark:bg-red-950/40 dark:text-red-300">{error}</p>}
      {message && <p className="rounded-lg border border-emerald-200 bg-emerald-50 px-3 py-2 text-sm text-emerald-800 dark:border-emerald-900 dark:bg-emerald-950/40 dark:text-emerald-300">{message}</p>}
    </>
  );
}

export function PageHeader({
  eyebrow,
  title,
  description,
  actions,
}: {
  eyebrow?: string;
  title: string;
  description?: string;
  actions?: ReactNode;
}) {
  return (
    <header className="flex flex-wrap items-end justify-between gap-4">
      <div className="min-w-0">
        {eyebrow && <p className="text-xs font-semibold uppercase tracking-wide text-sky-700 dark:text-sky-300">{eyebrow}</p>}
        <h1 className="text-2xl font-semibold tracking-tight text-slate-900 dark:text-white">{title}</h1>
        {description && <p className="mt-1 max-w-3xl text-sm leading-6 text-slate-500 dark:text-slate-400">{description}</p>}
      </div>
      {actions && <div className="flex flex-wrap items-center gap-2">{actions}</div>}
    </header>
  );
}

export type Choice = {
  id: string;
  label: string;
  fields?: { label: string; value: string }[];
};

export function IdSelect({
  label,
  value,
  onChange,
  options,
  required = true,
}: {
  label: string;
  value: string;
  onChange: (value: string) => void;
  options: Choice[];
  required?: boolean;
}) {
  const ordered = orderChoices(options);
  const picked = ordered.find((option) => option.id === value);
  const detailCount = picked?.fields?.length ?? 0;
  return (
    <div className="min-w-0 space-y-2">
      <Field label={label}>
        <select className={inputClass} value={value} required={required} onChange={(event) => onChange(event.target.value)}>
          <option value="">Select</option>
          {ordered.map((option) => (
            <option key={option.id} value={option.id}>{option.label}</option>
          ))}
        </select>
      </Field>
      {picked && detailCount > 0 && (
        <div
          className="grid min-w-0 gap-2 rounded-lg border border-sky-100 bg-sky-50 p-2 dark:border-sky-900 dark:bg-sky-950/40"
          style={{ gridTemplateColumns: `repeat(${detailCount}, minmax(0, 1fr))` }}
        >
          {picked.fields?.map((field) => (
            <label key={field.label} className="min-w-0 text-xs text-slate-500 dark:text-slate-400">
              {field.label}
              <input
                className="mt-0.5 h-8 w-full min-w-0 truncate rounded-lg border border-slate-300 bg-white px-2 text-xs text-slate-800 outline-none dark:border-slate-700 dark:bg-slate-950 dark:text-slate-100"
                readOnly
                size={1}
                title={field.value || "—"}
                value={field.value || "—"}
              />
            </label>
          ))}
        </div>
      )}
    </div>
  );
}

export function EnumSelect({
  value,
  values,
  onChange,
  allowEmpty = false,
  emptyLabel = "Select",
}: {
  value: string;
  values: readonly string[];
  onChange: (value: string) => void;
  allowEmpty?: boolean;
  emptyLabel?: string;
}) {
  return (
    <select className={inputClass} value={value} onChange={(event) => onChange(event.target.value)}>
      {allowEmpty && <option value="">{emptyLabel}</option>}
      {values.map((item) => (
        <option key={item} value={item}>{label(item)}</option>
      ))}
    </select>
  );
}

export function Field({ label, children }: { label: string; children: ReactNode }) {
  return (
    <label className="block text-sm text-slate-600 dark:text-slate-300">
      <span className="mb-1.5 block font-medium text-slate-700 dark:text-slate-200">{label}</span>
      {children}
    </label>
  );
}

export function Panel({ title, children }: { title: string; children: ReactNode }) {
  return (
    <section className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm dark:border-slate-800 dark:bg-slate-900 sm:p-6">
      <h2 className="text-lg font-semibold tracking-tight text-slate-900 dark:text-white">{title}</h2>
      <div className="mt-4 space-y-4">{children}</div>
    </section>
  );
}

export function DetailCard({ title, rows }: { title: string; rows: { label: string; value: string }[] }) {
  return (
    <div className="rounded-xl border border-slate-200 bg-slate-50 p-4 dark:border-slate-800 dark:bg-slate-950/50">
      <h3 className="text-sm font-semibold text-slate-900 dark:text-white">{title}</h3>
      <dl className="mt-3 grid gap-x-6 gap-y-3 sm:grid-cols-2">
        {rows.map((row) => (
          <div key={row.label} className="min-w-0">
            <dt className="text-xs font-medium uppercase tracking-wide text-slate-500">{row.label}</dt>
            <dd className="mt-1 break-words text-sm text-slate-900 dark:text-slate-100">{row.value || "—"}</dd>
          </div>
        ))}
      </dl>
    </div>
  );
}

export type RecordRow = {
  id: string;
  title: string;
  detail: string;
  columns?: { label: string; value: string }[];
};

export function RecordList({
  rows,
  selectedId,
  onSelect,
}: {
  rows: RecordRow[];
  selectedId?: string;
  onSelect?: (id: string) => void;
}) {
  const ordered = orderRecordRows(rows);
  const headers = ordered.find((row) => row.columns && row.columns.length > 0)?.columns?.map((column) => column.label) ?? ["Record", "Details"];
  return (
    <div className="overflow-x-auto rounded-xl border border-slate-200 dark:border-slate-800">
      {onSelect && <p className="border-b border-slate-200 px-3 py-2 text-xs text-slate-500 dark:border-slate-800">Select a row to fill the form.</p>}
      <table className="min-w-full border-collapse text-left text-sm">
        <thead className="bg-slate-50 text-xs font-medium tracking-wide text-slate-500 uppercase dark:bg-slate-950 dark:text-slate-400">
          <tr>
            {headers.map((header) => (
              <th key={header} className="px-3 py-2 font-medium">{header}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {ordered.map((row) => {
            const selected = selectedId === row.id;
            const cells = row.columns && row.columns.length > 0
              ? row.columns.map((column) => column.value)
              : [row.title, row.detail];
            return (
              <tr
                key={row.id}
                aria-selected={selected}
                className={`${onSelect ? "cursor-pointer" : ""} ${selected ? "bg-sky-50 dark:bg-sky-950/40" : "bg-white hover:bg-slate-50 dark:bg-slate-950/30 dark:hover:bg-slate-900"}`}
                onClick={onSelect ? () => onSelect(row.id) : undefined}
              >
                {cells.map((cell, index) => (
                  <td key={`${row.id}-${index}`} className={`px-3 py-2 align-top ${index === 0 ? "font-medium text-slate-800 dark:text-slate-100" : "text-slate-500 dark:text-slate-400"}`}>{cell || "—"}</td>
                ))}
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}
