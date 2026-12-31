import { useEffect, useId, useRef, useState } from "react";
import { Link } from "react-router-dom";
import {
  CloudSun,
  House,
  MapPinned,
  Package,
  Siren,
  ClipboardList,
  X,
  type LucideIcon,
} from "lucide-react";
import { buttonClass } from "../ui/FormBits";
import { ToneBadge } from "../ui/ToneBadge";
import { useAuth } from "../../context/AuthContext";
import { isStaff } from "../../lib/roles";
import {
  detailsHref,
  featureFromMarker,
  loadMapFeatureDetails,
  type MapFeatureDetails,
  type MapFeatureMarker,
} from "../../lib/mapFeature";

const kindIcons: Record<string, LucideIcon> = {
  Disaster: Siren,
  Zone: MapPinned,
  Shelter: House,
  Request: ClipboardList,
  Weather: CloudSun,
  Inventory: Package,
  "Selected point": MapPinned,
};

function safeColor(color: string): string {
  return /^#[0-9a-fA-F]{3,8}$/.test(color) ? color : "#64748b";
}

export default function MapFeatureDialog({
  marker,
  color,
  fallbackTitle,
  fallbackDetail,
  onClose,
}: {
  marker: MapFeatureMarker & { title?: string; label?: string; detail?: string; kind?: string };
  color: string;
  fallbackTitle: string;
  fallbackDetail?: string;
  onClose: () => void;
}) {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const titleId = useId();
  const closeRef = useRef<HTMLButtonElement>(null);
  const feature = featureFromMarker(marker);
  const [result, setResult] = useState<{
    markerId: string;
    details: MapFeatureDetails | null;
    error: string;
  } | null>(null);

  useEffect(() => {
    closeRef.current?.focus();
  }, [marker.id]);

  useEffect(() => {
    function onKey(event: KeyboardEvent) {
      if (event.key === "Escape") {
        onClose();
      }
    }
    document.addEventListener("keydown", onKey);
    return () => document.removeEventListener("keydown", onKey);
  }, [onClose]);

  useEffect(() => {
    if (!featureFromMarker(marker)) {
      return;
    }
    let active = true;
    loadMapFeatureDetails(marker, staff)
      .then((details) => {
        if (active) {
          setResult({ markerId: marker.id, details, error: "" });
        }
      })
      .catch((reason: unknown) => {
        if (active) {
          setResult({
            markerId: marker.id,
            details: null,
            error: reason instanceof Error ? reason.message : "The selected record could not be loaded.",
          });
        }
      });
    return () => {
      active = false;
    };
  }, [marker, staff]);

  const pointDetails: MapFeatureDetails | null = feature
    ? null
    : {
        type: "point",
        id: marker.id,
        kind: marker.kind?.trim() || "Selected point",
        title: fallbackTitle,
        fields: fallbackDetail ? [{ label: "Detail", value: fallbackDetail }] : [],
        detailsHref: null,
      };
  const current = result?.markerId === marker.id ? result : null;
  const loading = Boolean(feature) && !current;
  const error = current?.error ?? "";
  const details = feature ? current?.details ?? null : pointDetails;
  const kind = details?.kind || marker.kind || "Map feature";
  const title = details?.title || fallbackTitle;
  const Icon = kindIcons[kind] ?? MapPinned;
  const href = details?.detailsHref ?? (feature ? detailsHref(feature, staff) : null);

  return (
    <div
      role="dialog"
      aria-modal="false"
      aria-labelledby={titleId}
      className="flex max-h-[var(--drras-popup-max-h,min(22rem,58vh))] w-[min(22.5rem,var(--drras-popup-max-w,calc(100vw-2.75rem)))] flex-col overflow-hidden rounded-xl bg-white/95 shadow-lg ring-1 ring-slate-200/80 dark:bg-slate-900/95 dark:ring-slate-700"
      onClick={(event) => event.stopPropagation()}
      onPointerDown={(event) => event.stopPropagation()}
    >
      <div className="flex items-start gap-2 border-b border-slate-200 px-3 py-2.5 dark:border-slate-700">
        <span
          className="mt-1 flex h-8 w-8 shrink-0 items-center justify-center rounded-lg text-white"
          style={{ backgroundColor: safeColor(color) }}
        >
          <Icon size={16} strokeWidth={2.2} />
        </span>
        <div className="min-w-0 flex-1">
          <p className="text-[11px] font-semibold uppercase tracking-wide text-slate-500 dark:text-slate-400">{kind}</p>
          <h2 id={titleId} className="truncate text-sm font-semibold text-slate-900 dark:text-white">{title}</h2>
        </div>
        <button
          ref={closeRef}
          type="button"
          className="flex h-8 w-8 shrink-0 items-center justify-center rounded-md text-slate-500 hover:bg-slate-100 hover:text-slate-800 dark:hover:bg-slate-800 dark:hover:text-slate-100"
          aria-label="Close map details"
          onClick={onClose}
        >
          <X size={16} strokeWidth={2.2} />
        </button>
      </div>

      <div className="min-h-0 flex-1 overflow-y-auto px-3 py-2.5">
        {loading && (
          <div className="flex items-center gap-2 py-3 text-sm text-slate-500 dark:text-slate-400" role="status">
            <span className="h-4 w-4 animate-spin rounded-full border-2 border-slate-300 border-t-sky-600 dark:border-slate-600" aria-hidden="true" />
            Loading details…
          </div>
        )}
        {!loading && error && (
          <p className="rounded-lg border border-red-200 bg-red-50 px-2.5 py-2 text-sm text-red-700 dark:border-red-900 dark:bg-red-950/40 dark:text-red-300">
            {error}
          </p>
        )}
        {!loading && !error && details && details.fields.length === 0 && (
          <p className="text-sm text-slate-500 dark:text-slate-400">No additional details are recorded for this item.</p>
        )}
        {!loading && !error && details && details.fields.length > 0 && (
          <dl className="space-y-2">
            {details.fields.map((field) => (
              <div key={field.label} className="grid grid-cols-[7.25rem_minmax(0,1fr)] gap-2 text-sm">
                <dt className="text-xs font-medium uppercase tracking-wide text-slate-500 dark:text-slate-400">{field.label}</dt>
                <dd className="min-w-0 break-words text-slate-800 dark:text-slate-100">
                  {field.tone ? <ToneBadge value={field.value} column={field.tone} /> : field.value}
                </dd>
              </div>
            ))}
          </dl>
        )}
      </div>

      {href && (
        <div className="border-t border-slate-200 px-3 py-2.5 dark:border-slate-700">
          <Link to={href} className={`${buttonClass} w-full dark:bg-sky-600 dark:text-white dark:hover:bg-sky-500`}>
            View Details
          </Link>
        </div>
      )}
    </div>
  );
}
