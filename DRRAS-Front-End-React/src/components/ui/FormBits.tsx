import { useEffect, useMemo, useRef, useState, type ReactNode } from "react";
import {
  Ban,
  Check,
  CheckCircle,
  ChevronLeft,
  ChevronRight,
  CirclePause,
  Eye,
  EyeOff,
  History,
  LogOut,
  MapPin,
  PackageCheck,
  PackagePlus,
  Play,
  RefreshCw,
  Send,
  Shield,
  Trash2,
  Truck,
  UserCheck,
  UserMinus,
  UserPlus,
  UserX,
  XCircle,
  type LucideIcon,
} from "lucide-react";
import { useAnnounce } from "../../lib/alerts";
import { label } from "../../lib/catalog";
import { orderChoices, orderRecordRows } from "../../lib/urgency";
import { CellValue, columnKind } from "./CompactId";
import { ToneBadge } from "./ToneBadge";

const focusRing =
  "focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-sky-600";

const controlBase =
  "inline-flex h-10 items-center justify-center gap-2 rounded-lg px-4 text-sm font-medium transition disabled:cursor-not-allowed disabled:opacity-50";

const compactControl =
  "inline-flex h-8 items-center justify-center gap-1.5 rounded-md px-2.5 text-xs font-medium transition disabled:cursor-not-allowed disabled:opacity-50";

export const inputClass =
  "h-10 w-full rounded-lg border border-slate-300 bg-white px-3 text-sm text-slate-800 outline-none transition placeholder:text-slate-400 focus:border-sky-600 focus:ring-2 focus:ring-sky-600/20 disabled:cursor-not-allowed disabled:bg-slate-100 dark:border-slate-700 dark:bg-slate-950 dark:text-slate-100 dark:placeholder:text-slate-500 dark:focus:border-sky-400 dark:disabled:bg-slate-900";

export const textareaClass =
  "min-h-24 w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm leading-6 text-slate-800 outline-none transition placeholder:text-slate-400 focus:border-sky-600 focus:ring-2 focus:ring-sky-600/20 disabled:cursor-not-allowed disabled:bg-slate-100 dark:border-slate-700 dark:bg-slate-950 dark:text-slate-100 dark:placeholder:text-slate-500 dark:focus:border-sky-400 dark:disabled:bg-slate-900";

export const buttonClass =
  `${controlBase} bg-drras-navy text-white shadow-sm hover:bg-drras-navy-hover dark:bg-sky-800 dark:hover:bg-sky-700 ${focusRing}`;

export const secondaryButtonClass =
  `${controlBase} bg-sky-700 text-white shadow-sm hover:bg-sky-600 dark:bg-sky-700 dark:hover:bg-sky-600 ${focusRing}`;

export const quietButtonClass =
  `${controlBase} border border-slate-300 bg-white text-slate-700 hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-200 dark:hover:bg-slate-800 ${focusRing}`;

export const dangerButtonClass =
  `${controlBase} border border-red-200 bg-white text-red-700 hover:bg-red-50 dark:border-red-900 dark:bg-slate-900 dark:text-red-300 dark:hover:bg-red-950 ${focusRing}`;

export const tableButtonClass =
  `${compactControl} bg-drras-navy text-white shadow-sm hover:bg-drras-navy-hover dark:bg-sky-800 dark:hover:bg-sky-700 ${focusRing}`;

export const successTextClass = "text-sm text-sky-700 dark:text-sky-300";

export const successBannerClass =
  "rounded-lg border border-sky-200 bg-sky-50 px-3 py-2 text-sm text-sky-800 dark:border-sky-900 dark:bg-sky-950/40 dark:text-sky-200";

export const tableQuietButtonClass =
  `${compactControl} border border-slate-300 bg-white text-slate-700 hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-200 dark:hover:bg-slate-800 ${focusRing}`;

export const tableDangerButtonClass =
  `${compactControl} border border-red-200 bg-white text-red-700 hover:bg-red-50 dark:border-red-900 dark:bg-slate-900 dark:text-red-300 dark:hover:bg-red-950 ${focusRing}`;

export const tableSelectClass =
  "h-8 min-w-24 rounded-md border border-slate-300 bg-white px-2 text-xs text-slate-800 outline-none transition focus:border-sky-600 focus:ring-2 focus:ring-sky-600/20 disabled:cursor-not-allowed disabled:bg-slate-100 dark:border-slate-700 dark:bg-slate-950 dark:text-slate-100 dark:focus:border-sky-400 dark:disabled:bg-slate-900";

/** Equal width so action buttons in a list share vertical edges. */
export const actionSlotClass = "w-44 shrink-0 whitespace-nowrap";

export function TableActions({ children }: { children: ReactNode }) {
  return <div className="flex flex-nowrap items-center justify-end gap-1">{children}</div>;
}

const iconButtonBase =
  `inline-flex h-8 w-8 shrink-0 items-center justify-center rounded-md transition disabled:cursor-not-allowed disabled:opacity-50 ${focusRing}`;

const iconTones = {
  primary: "bg-drras-navy text-white shadow-sm hover:bg-drras-navy-hover dark:bg-sky-800 dark:hover:bg-sky-700",
  info: "bg-sky-700 text-white shadow-sm hover:bg-sky-600 dark:bg-sky-700 dark:hover:bg-sky-600",
  quiet: "border border-slate-300 bg-white text-slate-700 hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-200 dark:hover:bg-slate-800",
  danger: "border border-red-200 bg-white text-red-700 hover:bg-red-50 dark:border-red-900 dark:bg-slate-900 dark:text-red-300 dark:hover:bg-red-950",
} as const;

const namedActionIcons: Record<string, LucideIcon> = {
  Verify: CheckCircle,
  Reject: XCircle,
  Delete: Trash2,
  Enable: UserCheck,
  Disable: UserX,
  Withdraw: EyeOff,
  Republish: Send,
  Dispatch: Truck,
  Deliver: PackageCheck,
  Confirm: CheckCircle,
  Cancel: XCircle,
  "Cancel hold": XCircle,
  History: History,
  "Risk history": History,
  "Location history": MapPin,
  "Close membership": UserMinus,
  "Check out": LogOut,
  "Start task": Play,
  "Complete task": CheckCircle,
  "Release team": UserMinus,
  Complete: CheckCircle,
  Allocate: PackagePlus,
  Receive: PackagePlus,
  Recalculate: RefreshCw,
  View: Eye,
};

const statusActionIcons: Record<string, LucideIcon> = {
  ASSIGNED: UserPlus,
  IN_PROGRESS: Play,
  COMPLETED: CheckCircle,
  CANCELLED: XCircle,
  ACTIVE: Play,
  DISMISSED: XCircle,
  CONTAINED: Shield,
  RESOLVED: CheckCircle,
  FAILED: XCircle,
  OPEN: Check,
  SUSPENDED: CirclePause,
  CLOSED: Ban,
};

const dangerActions = new Set([
  "Delete",
  "Reject",
  "Cancel",
  "Cancel hold",
  "Disable",
  "Withdraw",
  "Release team",
  "Close membership",
  "CANCELLED",
  "FAILED",
  "DISMISSED",
  "CLOSED",
]);

export function TableIconButton({
  label: actionLabel,
  icon: Icon,
  tone = "quiet",
  disabled,
  onClick,
}: {
  label: string;
  icon: LucideIcon;
  tone?: keyof typeof iconTones;
  disabled?: boolean;
  onClick: () => void;
}) {
  return (
    <button
      type="button"
      className={`${iconButtonBase} ${iconTones[tone]}`}
      title={actionLabel}
      aria-label={actionLabel}
      disabled={disabled}
      onClick={onClick}
    >
      <Icon size={15} strokeWidth={2.2} aria-hidden="true" />
    </button>
  );
}

export function TableActionButton({
  action,
  disabled,
  onClick,
}: {
  action: string;
  disabled?: boolean;
  onClick: () => void;
}) {
  const icon = namedActionIcons[action] ?? statusActionIcons[action] ?? Check;
  const inspect = ["View", "History", "Risk history", "Location history"].includes(action);
  const finish = ["Complete", "Complete task", "Deliver", "Confirm", "COMPLETED", "RESOLVED"].includes(action);
  const primary = Boolean(statusActionIcons[action]) || ["Verify", "Dispatch", "Allocate", "Receive", "Start task", "Enable", "Republish"].includes(action);
  const tone = dangerActions.has(action) ? "danger" : inspect ? "info" : finish ? "info" : primary ? "primary" : "quiet";
  const text = statusActionIcons[action] ? label(action) : action;
  return <TableIconButton label={text} icon={icon} tone={tone} disabled={disabled} onClick={onClick} />;
}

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
    ? `${controlBase} bg-drras-navy text-white shadow-sm dark:bg-sky-800`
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
    <div className="flex w-full flex-wrap items-center gap-2" role="tablist" aria-label={label}>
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
      {message && <p className={successBannerClass}>{message}</p>}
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
                title={field.value || "-"}
                value={field.value || "-"}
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
    <section className="w-full rounded-2xl border border-slate-200 bg-white p-3 shadow-sm dark:border-slate-800 dark:bg-slate-900 sm:p-4">
      <h2 className="text-lg font-semibold tracking-tight text-slate-900 dark:text-white">{title}</h2>
      <div className="mt-3 space-y-3">{children}</div>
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
            <dd className="mt-1 break-words text-sm text-slate-900 dark:text-slate-100">
              <ToneBadge value={row.value || "-"} column={row.label} />
            </dd>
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
  actions?: ReactNode;
};

const PAGE_SIZES = [10, 25, 50] as const;

function cellAlign(kind: ReturnType<typeof columnKind>, header: string): string {
  if (header === "Action" || kind === "number") {
    return "text-right";
  }
  if (kind === "status") {
    return "text-center";
  }
  return "text-left";
}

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
  const dataHeaders = ordered.find((row) => row.columns && row.columns.length > 0)?.columns?.map((column) => column.label) ?? ["Record", "Details"];
  const hasActions = ordered.some((row) => row.actions);
  const headers = hasActions ? [...dataHeaders, "Action"] : dataHeaders;
  const [query, setQuery] = useState("");
  const [pageSize, setPageSize] = useState<(typeof PAGE_SIZES)[number]>(10);
  const [page, setPage] = useState(0);
  const lastSelectedId = useRef(selectedId);
  const showTools = ordered.length > 8;

  const filtered = useMemo(() => {
    const needle = query.trim().toLowerCase();
    if (!needle) {
      return ordered;
    }
    return ordered.filter((row) => {
      const values = row.columns && row.columns.length > 0
        ? row.columns.map((column) => column.value)
        : [row.title, row.detail];
      return [row.id, row.title, row.detail, ...values].some((value) => value.toLowerCase().includes(needle));
    });
  }, [ordered, query]);

  const pageCount = Math.max(1, Math.ceil(filtered.length / pageSize));
  const safePage = Math.min(page, pageCount - 1);
  const visible = showTools ? filtered.slice(safePage * pageSize, safePage * pageSize + pageSize) : filtered;

  useEffect(() => {
    if (lastSelectedId.current === selectedId) {
      return;
    }
    lastSelectedId.current = selectedId;
    if (!selectedId || !showTools) {
      return;
    }
    const index = filtered.findIndex((row) => row.id === selectedId);
    if (index >= 0) {
      setPage(Math.floor(index / pageSize));
    }
  }, [selectedId, filtered, pageSize, showTools]);
  const kinds = dataHeaders.map((header, index) => columnKind(header, ordered.map((row) => {
    const cells = row.columns && row.columns.length > 0
      ? row.columns.map((column) => column.value)
      : [row.title, row.detail];
    return cells[index] ?? "";
  })));

  return (
    <div className="w-full max-w-full overflow-hidden rounded-xl border border-slate-200 dark:border-slate-800">
      {onSelect && <p className="border-b border-slate-200 px-2.5 py-1.5 text-xs text-slate-500 dark:border-slate-800">Select a row to fill the form.</p>}
      {showTools && (
        <div className="flex flex-wrap items-center gap-2 border-b border-slate-200 px-2.5 py-1.5 dark:border-slate-800">
          <input
            className="h-8 min-w-40 flex-1 rounded-md border border-slate-300 bg-white px-2 text-xs text-slate-800 outline-none focus:border-sky-600 focus:ring-2 focus:ring-sky-600/20 dark:border-slate-700 dark:bg-slate-950 dark:text-slate-100"
            value={query}
            placeholder="Search records"
            aria-label="Search records"
            onChange={(event) => {
              setQuery(event.target.value);
              setPage(0);
            }}
          />
          <label className="flex items-center gap-1 text-xs text-slate-500">
            Rows
            <select
              className="h-8 rounded-md border border-slate-300 bg-white px-1.5 text-xs dark:border-slate-700 dark:bg-slate-950"
              value={pageSize}
              onChange={(event) => {
                setPageSize(Number(event.target.value) as (typeof PAGE_SIZES)[number]);
                setPage(0);
              }}
            >
              {PAGE_SIZES.map((size) => <option key={size} value={size}>{size}</option>)}
            </select>
          </label>
        </div>
      )}
      <div className="max-h-[min(32rem,70vh)] overflow-auto">
        <table className="w-full min-w-full border-collapse text-left text-sm">
          <thead className="sticky top-0 z-10 bg-slate-50 text-xs font-medium tracking-wide text-slate-500 uppercase dark:bg-slate-950 dark:text-slate-400">
            <tr>
              {headers.map((header, index) => (
                <th
                  key={header}
                  className={`whitespace-nowrap border-b border-slate-200 px-2 py-1.5 font-medium dark:border-slate-800 ${cellAlign(kinds[index] ?? "text", header)} ${header === "Action" ? "lg:sticky lg:right-0 lg:z-20 border-l bg-slate-50 dark:bg-slate-950" : ""} ${kinds[index] === "id" ? "w-[7.5rem]" : ""}`}
                >
                  {header}
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {visible.length === 0 && (
              <tr>
                <td className="px-2 py-4 text-center text-sm text-slate-500" colSpan={headers.length}>No matching records.</td>
              </tr>
            )}
            {visible.map((row) => {
              const selected = selectedId === row.id;
              const cells = row.columns && row.columns.length > 0
                ? row.columns.map((column) => column.value)
                : [row.title, row.detail];
              return (
                <tr
                  key={row.id}
                  aria-selected={selected}
                  className={`group border-b border-slate-100 dark:border-slate-800 ${onSelect ? "cursor-pointer" : ""} ${selected ? "bg-sky-50 dark:bg-sky-950/40" : "bg-white hover:bg-slate-50 dark:bg-slate-950/30 dark:hover:bg-slate-900"}`}
                  onClick={onSelect ? () => onSelect(row.id) : undefined}
                >
                  {cells.map((cell, index) => (
                    <td
                      key={`${row.id}-${index}`}
                      className={`px-2 py-1.5 align-top ${cellAlign(kinds[index] ?? "text", dataHeaders[index] ?? "")} ${index === 0 ? "font-medium text-slate-800 dark:text-slate-100" : "text-slate-500 dark:text-slate-400"} ${kinds[index] === "number" ? "tabular-nums whitespace-nowrap" : ""} ${kinds[index] === "date" || kinds[index] === "status" || kinds[index] === "id" ? "whitespace-nowrap" : "min-w-[8rem]"}`}
                    >
                      <CellValue value={cell} kind={kinds[index] ?? "text"} column={dataHeaders[index]} />
                    </td>
                  ))}
                  {hasActions && (
                    <td
                      className={`lg:sticky lg:right-0 lg:z-10 border-l border-slate-200 px-2 py-1.5 text-right align-top dark:border-slate-800 ${selected ? "bg-sky-50 dark:bg-sky-950/40" : "bg-white group-hover:bg-slate-50 dark:bg-slate-950/30 dark:group-hover:bg-slate-900"}`}
                      onClick={(event) => event.stopPropagation()}
                    >
                      {row.actions ?? <span className="text-slate-400">-</span>}
                    </td>
                  )}
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
      {showTools && (
        <div className="flex flex-wrap items-center justify-between gap-2 px-2.5 py-1.5 text-xs text-slate-500">
          <span>{filtered.length} record{filtered.length === 1 ? "" : "s"}</span>
          <div className="flex items-center gap-1">
            <TableIconButton label="Previous page" icon={ChevronLeft} disabled={safePage === 0} onClick={() => setPage(safePage - 1)} />
            <span>{safePage + 1} / {pageCount}</span>
            <TableIconButton label="Next page" icon={ChevronRight} disabled={safePage >= pageCount - 1} onClick={() => setPage(safePage + 1)} />
          </div>
        </div>
      )}
    </div>
  );
}
