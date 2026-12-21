import { useEffect, useState, type CSSProperties } from "react";
import { Link } from "react-router-dom";
import { api } from "../../lib/api";
import { label } from "../../lib/catalog";
import { rowsOf, type PageBody } from "../../lib/records";

type Alert = {
  id: string;
  title: string;
  message: string;
  severity: string;
  active?: boolean;
};

type Disaster = {
  id: string;
  disasterType: string;
  description: string;
  status?: string;
  severity?: string;
};

type Warning = {
  id: string;
  href: string;
  badge: string;
  tone: "critical" | "high" | "medium" | "low";
  text: string;
};

type WarningRow = Warning & { key: string };

const severityRank: Record<string, number> = { CRITICAL: 0, HIGH: 1, MEDIUM: 2, LOW: 3 };
const refreshMs = 30_000;

const badgeClass: Record<Warning["tone"], string> = {
  critical: "bg-red-700 text-white",
  high: "bg-red-600 text-white",
  medium: "bg-amber-600 text-white",
  low: "bg-slate-600 text-white",
};

function toneOf(severity?: string): Warning["tone"] {
  if (severity === "CRITICAL") {
    return "critical";
  }
  if (severity === "HIGH") {
    return "high";
  }
  if (severity === "LOW") {
    return "low";
  }
  return "medium";
}

function highRisk(severity?: string): boolean {
  return severity === "HIGH" || severity === "CRITICAL";
}

function warningsFrom(alerts: Alert[], disasters: Disaster[]): Warning[] {
  const alertRows = alerts
    .filter((row) => highRisk(row.severity) && row.active !== false && row.title?.trim())
    .sort((left, right) => (severityRank[left.severity] ?? 9) - (severityRank[right.severity] ?? 9))
    .map((row) => {
      const title = row.title.trim();
      const message = row.message?.trim() ?? "";
      return {
        id: `alert-${row.id}`,
        href: "/alerts",
        badge: label(row.severity),
        tone: toneOf(row.severity),
        text: message && message !== title ? `${title} - ${message}` : title,
      };
    });

  const disasterRows = disasters
    .filter((row) => highRisk(row.severity))
    .sort((left, right) => (severityRank[left.severity ?? ""] ?? 9) - (severityRank[right.severity ?? ""] ?? 9))
    .map((row) => ({
      id: `disaster-${row.id}`,
      href: "/operations",
      badge: label(row.disasterType),
      tone: toneOf(row.severity),
      text: `${label(row.status ?? "ACTIVE")} - ${row.description?.trim() || "Ongoing disaster"}`,
    }));

  return [...alertRows, ...disasterRows];
}

function loopRows(warnings: Warning[]): WarningRow[] {
  const unitChars = warnings.reduce((sum, item) => sum + item.badge.length + item.text.length + 4, 0);
  const repeats = unitChars < 180 ? Math.ceil(180 / Math.max(unitChars, 1)) : 1;
  const rows: WarningRow[] = [];
  for (let copy = 0; copy < repeats; copy += 1) {
    warnings.forEach((item) => {
      rows.push({ ...item, key: `${item.id}-${copy}` });
    });
  }
  return rows;
}

function loopDuration(rows: WarningRow[]): string {
  const chars = rows.reduce((sum, item) => sum + item.badge.length + item.text.length + 4, 0);
  return `${Math.min(150, Math.max(18, Math.round(chars * 0.13)))}s`;
}

function usePrefersReducedMotion(): boolean {
  const [reduced, setReduced] = useState(false);

  useEffect(() => {
    const media = window.matchMedia("(prefers-reduced-motion: reduce)");
    const apply = () => setReduced(media.matches);
    apply();
    media.addEventListener("change", apply);
    return () => media.removeEventListener("change", apply);
  }, []);

  return reduced;
}

function useWarningFeed(): Warning[] | null {
  const [warnings, setWarnings] = useState<Warning[] | null>(null);

  useEffect(() => {
    let active = true;

    async function load() {
      try {
        const [alerts, disasters] = await Promise.all([
          api<Alert[] | PageBody<Alert>>("/api/v1/alerts/active"),
          api<Disaster[] | PageBody<Disaster>>("/api/v1/disaster-events/active"),
        ]);
        if (active) {
          setWarnings(warningsFrom(rowsOf(alerts), rowsOf(disasters)));
        }
      } catch {
        if (active) {
          setWarnings((current) => current ?? []);
        }
      }
    }

    load();
    const timer = window.setInterval(load, refreshMs);
    return () => {
      active = false;
      window.clearInterval(timer);
    };
  }, []);

  return warnings;
}

function WarningLink({ item, hidden, compact }: { item: Warning; hidden?: boolean; compact?: boolean }) {
  return (
    <Link
      to={item.href}
      tabIndex={hidden ? -1 : undefined}
      title={item.text}
      className={`inline-flex items-center gap-2 text-sm leading-5 text-red-900 hover:underline focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-red-600 dark:text-red-50 ${compact ? "min-w-0" : "shrink-0 px-6"}`}
    >
      <span className={`shrink-0 rounded px-1.5 py-0.5 text-[11px] font-bold tracking-wide uppercase ${badgeClass[item.tone]}`}>
        {item.badge}
      </span>
      <span className={`font-medium ${compact ? "truncate" : "whitespace-nowrap"}`}>{item.text}</span>
    </Link>
  );
}

function QuietNotice() {
  return (
    <p className="min-w-0 flex-1 text-sm leading-5 text-red-800 dark:text-red-100">
      <span className="font-semibold text-red-700 dark:text-red-200">Active disaster warnings.</span>{" "}
      Monitor official disaster updates and emergency notifications.
    </p>
  );
}

function DisasterWarningBanner() {
  const warnings = useWarningFeed();
  const reducedMotion = usePrefersReducedMotion();
  const [index, setIndex] = useState(0);
  const items = warnings ?? [];

  useEffect(() => {
    if (!reducedMotion || items.length < 2) {
      return;
    }
    const timer = window.setInterval(() => {
      setIndex((current) => (current + 1) % items.length);
    }, 6000);
    return () => window.clearInterval(timer);
  }, [reducedMotion, items.length]);

  if (warnings === null) {
    return (
      <p className="min-w-0 flex-1 text-sm leading-5 text-red-800 dark:text-red-100">
        Reading active disaster warnings…
      </p>
    );
  }

  if (items.length === 0) {
    return <QuietNotice />;
  }

  if (reducedMotion) {
    const current = items[index % items.length];
    return (
      <div className="flex min-w-0 flex-1 items-center gap-2" aria-live="off">
        <WarningLink item={current} compact />
        {items.length > 1 && (
          <span className="shrink-0 text-xs font-semibold text-red-700 dark:text-red-200">
            {((index % items.length) + 1)} / {items.length}
          </span>
        )}
      </div>
    );
  }

  const rows = loopRows(items);
  const duration = loopDuration(rows);

  return (
    <div className="min-w-0 flex-1 overflow-hidden" role="region" aria-label="High-risk disaster warnings">
      <div
        className="drras-warning-loop flex w-max items-center"
        style={{ "--drras-warning-duration": duration } as CSSProperties}
      >
        <div className="flex shrink-0 items-center">
          {rows.map((item) => (
            <WarningLink key={item.key} item={item} />
          ))}
        </div>
        <div className="flex shrink-0 items-center" aria-hidden="true" inert>
          {rows.map((item) => (
            <WarningLink key={`copy-${item.key}`} item={item} hidden />
          ))}
        </div>
      </div>
    </div>
  );
}

export default DisasterWarningBanner;
