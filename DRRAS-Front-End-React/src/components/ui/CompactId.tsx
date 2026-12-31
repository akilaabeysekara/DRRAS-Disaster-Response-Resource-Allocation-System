import { useEffect, useId, useRef, useState } from "react";
import { createPortal } from "react-dom";
import { formatUuid, isUuid, uuidsIn } from "../../lib/identifiers";
import { ToneBadge } from "./ToneBadge";

export function CompactId({ value }: { value: string }) {
  const full = value.trim();
  const compact = formatUuid(full);
  const [open, setOpen] = useState(false);
  const [copied, setCopied] = useState(false);
  const buttonRef = useRef<HTMLButtonElement>(null);
  const panelRef = useRef<HTMLDivElement>(null);
  const panelId = useId();
  const [coords, setCoords] = useState({ top: 0, left: 0 });

  useEffect(() => {
    if (!open) {
      return;
    }
    function place() {
      const rect = buttonRef.current?.getBoundingClientRect();
      if (!rect) {
        return;
      }
      const width = 280;
      const left = Math.min(Math.max(8, rect.left), window.innerWidth - width - 8);
      const below = rect.bottom + 6;
      const top = below + 88 > window.innerHeight ? Math.max(8, rect.top - 94) : below;
      setCoords({ top, left });
    }
    place();
    function onPointer(event: PointerEvent) {
      const target = event.target as Node;
      if (buttonRef.current?.contains(target) || panelRef.current?.contains(target)) {
        return;
      }
      setOpen(false);
    }
    function onKey(event: KeyboardEvent) {
      if (event.key === "Escape") {
        setOpen(false);
        buttonRef.current?.focus();
      }
    }
    window.addEventListener("resize", place);
    window.addEventListener("scroll", place, true);
    document.addEventListener("pointerdown", onPointer);
    document.addEventListener("keydown", onKey);
    return () => {
      window.removeEventListener("resize", place);
      window.removeEventListener("scroll", place, true);
      document.removeEventListener("pointerdown", onPointer);
      document.removeEventListener("keydown", onKey);
    };
  }, [open]);

  async function copy() {
    try {
      await navigator.clipboard.writeText(full);
      setCopied(true);
      window.setTimeout(() => setCopied(false), 1500);
    } catch {
      setCopied(false);
    }
  }

  if (!full || full === "-") {
    return <span>-</span>;
  }

  if (!isUuid(full)) {
    return <span className="break-all font-mono text-xs">{full}</span>;
  }

  return (
    <>
      <button
        ref={buttonRef}
        type="button"
        className="inline-flex max-w-full items-center rounded px-0.5 font-mono text-xs tracking-tight text-slate-600 underline decoration-slate-300 underline-offset-2 hover:text-slate-900 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-sky-600 dark:text-slate-300 dark:decoration-slate-600 dark:hover:text-white"
        title={full}
        aria-expanded={open}
        aria-controls={panelId}
        aria-label={`Identifier ${compact}. Show complete value`}
        onClick={(event) => {
          event.stopPropagation();
          setOpen((current) => !current);
        }}
      >
        <span className="whitespace-nowrap">{compact}</span>
      </button>
      {open && createPortal(
        <div
          ref={panelRef}
          id={panelId}
          role="dialog"
          aria-label="Complete identifier"
          className="fixed z-50 w-[min(17.5rem,calc(100vw-1rem))] rounded-lg border border-slate-200 bg-white p-2 shadow-lg dark:border-slate-700 dark:bg-slate-900"
          style={{ top: coords.top, left: coords.left }}
          onClick={(event) => event.stopPropagation()}
        >
          <p className="break-all font-mono text-xs text-slate-800 dark:text-slate-100">{full}</p>
          <div className="mt-2 flex items-center justify-between gap-2">
            <button
              type="button"
              className="rounded-md border border-slate-300 px-2 py-1 text-xs font-medium text-slate-700 hover:bg-slate-50 dark:border-slate-600 dark:text-slate-200 dark:hover:bg-slate-800"
              onClick={copy}
            >
              {copied ? "Copied" : "Copy"}
            </button>
            <button
              type="button"
              className="rounded-md px-2 py-1 text-xs text-slate-500 hover:bg-slate-50 dark:hover:bg-slate-800"
              onClick={() => setOpen(false)}
            >
              Close
            </button>
          </div>
        </div>,
        document.body,
      )}
    </>
  );
}

function MixedValue({ value }: { value: string }) {
  const ids = uuidsIn(value);
  if (ids.length === 0) {
    return <span className="block whitespace-normal break-words">{value}</span>;
  }
  const parts: { text: string; uuid?: boolean }[] = [];
  let rest = value;
  ids.forEach((id) => {
    const index = rest.toLowerCase().indexOf(id.toLowerCase());
    if (index < 0) {
      return;
    }
    if (index > 0) {
      parts.push({ text: rest.slice(0, index) });
    }
    parts.push({ text: rest.slice(index, index + id.length), uuid: true });
    rest = rest.slice(index + id.length);
  });
  if (rest) {
    parts.push({ text: rest });
  }
  return (
    <span className="inline-flex flex-wrap items-center gap-x-1 whitespace-normal break-words">
      {parts.map((part, index) => (
        part.uuid ? <CompactId key={`${part.text}-${index}`} value={part.text} /> : <span key={`${part.text}-${index}`}>{part.text}</span>
      ))}
    </span>
  );
}

export function CellValue({ value, kind, column }: { value: string; kind: ColumnKind; column?: string }) {
  const text = value || "-";
  if (text === "-") {
    return <span>-</span>;
  }
  if (isUuid(text)) {
    return <CompactId value={text} />;
  }
  if (kind === "id") {
    return <span className="break-all font-mono text-xs">{text}</span>;
  }
  if (kind === "status") {
    return <ToneBadge value={text} column={column} />;
  }
  if (kind === "number" || kind === "date") {
    return <span className="whitespace-nowrap">{text}</span>;
  }
  if (uuidsIn(text).length > 0) {
    return <MixedValue value={text} />;
  }
  if (text.includes("\n")) {
    return <span className="block whitespace-pre-wrap break-words">{text}</span>;
  }
  return <span className="block whitespace-normal break-words">{text}</span>;
}

export type ColumnKind = "id" | "number" | "date" | "status" | "text";

export function columnKind(label: string, values: string[]): ColumnKind {
  const key = label.toLowerCase().replace(/[\s_]+/g, "");
  if (key === "id" || key.endsWith("id") || key === "donation" || key === "resource" || key === "request" || key === "package" || key === "inventory") {
    const sample = values.filter((value) => value && value !== "-");
    if (sample.length === 0 || sample.some((value) => isUuid(value))) {
      return "id";
    }
  }
  if (values.some((value) => isUuid(value))) {
    return "id";
  }
  if (["quantity", "amount", "packages", "people", "onhand", "free", "reserved", "available", "capacity", "lat", "lng", "latitude", "longitude", "temperature", "rain", "rainfall", "wind", "windspeed", "humidity", "cost", "score", "distancekm", "suggested", "freebeds", "openrequests"].includes(key)) {
    return "number";
  }
  if (["when", "start", "end", "date", "created", "updated", "time", "recorded"].includes(key) || key.endsWith("at")) {
    return "date";
  }
  if (["status", "priority", "severity", "role", "type", "identity", "condition", "active"].includes(key)) {
    return "status";
  }
  return "text";
}
