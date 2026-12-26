import { useEffect, useRef, useState } from "react";
import L from "leaflet";
import { LocateFixed, Minus, Plus, X } from "lucide-react";
import "leaflet/dist/leaflet.css";
import { announce } from "../../lib/alerts";
import { readCurrentDeviceLocation } from "../../lib/deviceLocation";
import { sriLankaMapBounds, type MapLegendItem } from "./mapLayers";

export type MapMarker = {
  id: string;
  latitude: number;
  longitude: number;
  color: string;
  label: string;
  title?: string;
  detail?: string;
  kind?: string;
  polygon?: string | null;
};

type LeafletMapProps = {
  markers: MapMarker[];
  selected?: { latitude: number; longitude: number } | null;
  onSelect?: (latitude: number, longitude: number) => void;
  className?: string;
  legend?: MapLegendItem[];
  onToggleLayer?: (id: string) => void;
  status?: string;
  locateSelects?: boolean;
  compactLegend?: boolean;
};

function safeColor(color: string): string {
  return /^#[0-9a-fA-F]{3,8}$/.test(color) ? color : "#64748b";
}

function dotIcon(color: string, selected = false): L.DivIcon {
  const size = selected ? 22 : 18;
  return L.divIcon({
    className: selected ? "drras-map-dot drras-map-dot-selected" : "drras-map-dot",
    html: `<span style="background:${safeColor(color)}"></span>`,
    iconSize: [size, size],
    iconAnchor: [size / 2, size / 2],
  });
}

function parsePolygon(value: string | null | undefined): GeoJSON.GeoJSON | null {
  if (!value) {
    return null;
  }
  try {
    const parsed = JSON.parse(value) as GeoJSON.GeoJSON;
    if (parsed && typeof parsed === "object" && "type" in parsed) {
      return parsed;
    }
  } catch {
    return null;
  }
  return null;
}

const controlButtonClass =
  "flex h-10 w-10 items-center justify-center bg-white text-slate-700 shadow-md ring-1 ring-slate-200/80 transition hover:bg-slate-50 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-sky-600 disabled:cursor-wait disabled:opacity-60 dark:bg-slate-900 dark:text-slate-100 dark:ring-slate-700 dark:hover:bg-slate-800";

function fitSriLanka(map: L.Map) {
  map.fitBounds(sriLankaMapBounds, { padding: [28, 28], animate: false });
}

export default function LeafletMap({
  markers,
  selected,
  onSelect,
  className = "h-[420px]",
  legend,
  onToggleLayer,
  status,
  locateSelects = Boolean(onSelect),
  compactLegend = false,
}: LeafletMapProps) {
  const elementRef = useRef<HTMLDivElement | null>(null);
  const mapRef = useRef<L.Map | null>(null);
  const layerRef = useRef<L.LayerGroup | null>(null);
  const userLayerRef = useRef<L.LayerGroup | null>(null);
  const [activeMarker, setActiveMarker] = useState<MapMarker | null>(null);
  const [userPoint, setUserPoint] = useState<{ latitude: number; longitude: number } | null>(null);
  const [locating, setLocating] = useState(false);
  const [legendOpen, setLegendOpen] = useState(true);

  useEffect(() => {
    if (!elementRef.current || mapRef.current) {
      return;
    }
    const element = elementRef.current;
    const map = L.map(element, { zoomControl: false, attributionControl: true });
    fitSriLanka(map);
    L.tileLayer("https://tile.openstreetmap.org/{z}/{x}/{y}.png", {
      attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
      referrerPolicy: "strict-origin-when-cross-origin",
    }).addTo(map);
    mapRef.current = map;
    let userMoved = false;
    let fitting = false;
    const markMoved = () => {
      if (!fitting) {
        userMoved = true;
      }
    };
    map.on("zoomstart", markMoved);
    map.on("dragstart", markMoved);
    const showDefaultIsland = () => {
      fitting = true;
      map.invalidateSize();
      if (!userMoved && element.clientWidth > 0 && element.clientHeight > 0) {
        fitSriLanka(map);
      }
      fitting = false;
    };
    const observer = new ResizeObserver(() => {
      showDefaultIsland();
    });
    observer.observe(element);
    return () => {
      observer.disconnect();
      map.remove();
      mapRef.current = null;
    };
  }, []);

  useEffect(() => {
    const map = mapRef.current;
    if (!map) {
      return;
    }
    const handler = (event: L.LeafletMouseEvent) => {
      if (onSelect) {
        onSelect(event.latlng.lat, event.latlng.lng);
        return;
      }
      setActiveMarker(null);
    };
    map.on("click", handler);
    return () => {
      map.off("click", handler);
    };
  }, [onSelect]);

  useEffect(() => {
    const map = mapRef.current;
    if (!map) {
      return;
    }
    layerRef.current?.remove();
    const dots = L.layerGroup();
    markers.forEach((marker) => {
      if (!Number.isFinite(marker.latitude) || !Number.isFinite(marker.longitude)) {
        return;
      }
      const isActive = activeMarker?.id === marker.id;
      const polygon = parsePolygon(marker.polygon);
      if (polygon) {
        const shape = L.geoJSON(polygon, {
          style: {
            color: safeColor(marker.color),
            weight: isActive ? 3 : 2,
            fillColor: safeColor(marker.color),
            fillOpacity: isActive ? 0.28 : 0.18,
          },
        });
        shape.on("click", (event) => {
          L.DomEvent.stopPropagation(event);
          setActiveMarker(marker);
        });
        shape.addTo(dots);
      }
      const point = L.marker([marker.latitude, marker.longitude], {
        icon: dotIcon(marker.color, isActive),
        keyboard: true,
        title: marker.title?.trim() || marker.label,
      });
      point.on("click", (event) => {
        L.DomEvent.stopPropagation(event);
        setActiveMarker(marker);
      });
      point.addTo(dots);
    });
    if (selected && Number.isFinite(selected.latitude) && Number.isFinite(selected.longitude)) {
      const pin = L.circleMarker([selected.latitude, selected.longitude], {
        radius: 8,
        color: "#1d4ed8",
        weight: 2,
        fillColor: "#60a5fa",
        fillOpacity: 0.45,
      });
      pin.on("click", (event) => {
        L.DomEvent.stopPropagation(event);
        setActiveMarker({
          id: "selected-point",
          latitude: selected.latitude,
          longitude: selected.longitude,
          color: "#2563eb",
          kind: "Selected point",
          label: "Selected point",
          title: "Selected point",
          detail: `Latitude ${selected.latitude.toFixed(5)}, longitude ${selected.longitude.toFixed(5)}.`,
        });
      });
      pin.addTo(dots);
    }
    dots.addTo(map);
    layerRef.current = dots;
  }, [markers, selected, activeMarker?.id]);

  useEffect(() => {
    const map = mapRef.current;
    if (!map || !selected || !Number.isFinite(selected.latitude) || !Number.isFinite(selected.longitude)) {
      return;
    }
    map.flyTo([selected.latitude, selected.longitude], Math.max(map.getZoom(), 12), { duration: 0.6 });
  }, [selected]);

  useEffect(() => {
    const map = mapRef.current;
    if (!map) {
      return;
    }
    userLayerRef.current?.remove();
    if (!userPoint) {
      userLayerRef.current = null;
      return;
    }
    const group = L.layerGroup();
    L.circleMarker([userPoint.latitude, userPoint.longitude], {
      radius: 8,
      color: "#1d4ed8",
      weight: 3,
      fillColor: "#3b82f6",
      fillOpacity: 0.9,
    }).addTo(group);
    group.addTo(map);
    userLayerRef.current = group;
  }, [userPoint]);

  async function locate() {
    const map = mapRef.current;
    if (!map || locating) {
      return;
    }
    setLocating(true);
    const fix = await readCurrentDeviceLocation();
    setLocating(false);
    if (!fix.ok) {
      announce("error", fix.message);
      return;
    }
    setUserPoint({ latitude: fix.latitude, longitude: fix.longitude });
    map.flyTo([fix.latitude, fix.longitude], Math.max(map.getZoom(), 13), { duration: 0.6 });
    if (locateSelects && onSelect) {
      onSelect(fix.latitude, fix.longitude);
    }
  }

  const card = activeMarker && (
    activeMarker.id === "selected-point" || markers.some((marker) => marker.id === activeMarker.id)
  ) ? activeMarker : null;
  const cardTitle = card?.title?.trim() || card?.label || "";
  const cardDetail = card?.detail?.trim() || (card && card.label !== cardTitle ? card.label : "");

  return (
    <div className={`drras-map-shell relative w-full overflow-hidden ${className}`} style={{ isolation: "isolate" }}>
      <div
        ref={elementRef}
        className="absolute inset-0 h-full w-full"
        style={{ position: "absolute", zIndex: 0 }}
      />

      {legend && legend.length > 0 && (
        <div className={`pointer-events-none absolute z-[500] ${compactLegend ? "left-2 top-2 max-w-[min(8.75rem,calc(100%-4.25rem))]" : "left-3 top-3 max-w-[min(15.5rem,calc(100%-5.75rem))]"}`}>
          <div className={`pointer-events-auto overflow-hidden bg-white/95 shadow-md ring-1 ring-slate-200/80 dark:bg-slate-900/95 dark:ring-slate-700 ${compactLegend ? "rounded-lg" : "rounded-xl"}`}>
            <button
              type="button"
              className={`flex w-full items-center justify-between text-left font-semibold tracking-wide text-slate-700 dark:text-slate-200 ${compactLegend ? "gap-2 px-2 py-1 text-[11px]" : "gap-3 px-3 py-2 text-xs"}`}
              aria-expanded={legendOpen}
              onClick={() => setLegendOpen((open) => !open)}
            >
              Map layers
              <span className={`font-medium text-slate-500 ${compactLegend ? "text-[10px]" : "text-[11px]"}`}>{legendOpen ? "Hide" : "Show"}</span>
            </button>
            {legendOpen && (
              <ul className={`overflow-y-auto border-t border-slate-200 dark:border-slate-700 ${compactLegend ? "max-h-[min(10rem,38vh)] space-y-0 px-1 py-1" : "max-h-[min(18rem,45vh)] space-y-0.5 px-1.5 py-1.5"}`}>
                {legend.map((item) => (
                  <li key={item.id}>
                    <button
                      type="button"
                      aria-pressed={item.enabled}
                      onClick={() => onToggleLayer?.(item.id)}
                      className={`flex w-full items-center text-left transition ${compactLegend ? "gap-1.5 rounded-md px-1.5 py-0.5 text-[11px] leading-4" : "gap-2 rounded-lg px-2 py-1.5 text-sm"} ${
                        item.enabled
                          ? "text-slate-800 hover:bg-slate-100 dark:text-slate-100 dark:hover:bg-slate-800"
                          : "text-slate-400 hover:bg-slate-50 dark:text-slate-500 dark:hover:bg-slate-800/70"
                      }`}
                    >
                      <span
                        className={`shrink-0 rounded-full border border-white shadow-sm ${compactLegend ? "h-2 w-2" : "h-2.5 w-2.5"}`}
                        style={{ backgroundColor: item.enabled ? item.color : "#cbd5e1" }}
                      />
                      <span className={item.enabled ? "" : "line-through"}>{item.label}</span>
                    </button>
                  </li>
                ))}
              </ul>
            )}
          </div>
        </div>
      )}

      <div className="absolute right-3 top-3 z-[500] flex flex-col gap-2">
        <div className="overflow-hidden rounded-lg">
          <button
            type="button"
            className={`${controlButtonClass} rounded-t-lg border-b border-slate-200 dark:border-slate-700`}
            aria-label="Zoom in"
            onClick={() => mapRef.current?.zoomIn()}
          >
            <Plus size={18} strokeWidth={2.2} />
          </button>
          <button
            type="button"
            className={`${controlButtonClass} rounded-b-lg`}
            aria-label="Zoom out"
            onClick={() => mapRef.current?.zoomOut()}
          >
            <Minus size={18} strokeWidth={2.2} />
          </button>
        </div>
        <button
          type="button"
          className={`${controlButtonClass} rounded-lg`}
          aria-label="Show current location"
          disabled={locating}
          onClick={() => {
            void locate();
          }}
        >
          <LocateFixed size={18} strokeWidth={2.2} />
        </button>
      </div>

      {status && (
        <p className="absolute bottom-8 left-1/2 z-[500] max-w-[min(22rem,calc(100%-1.5rem))] -translate-x-1/2 rounded-full bg-white/95 px-3 py-1.5 text-center text-xs font-medium text-slate-600 shadow-md ring-1 ring-slate-200/80 dark:bg-slate-900/95 dark:text-slate-300 dark:ring-slate-700">
          {status}
        </p>
      )}

      {card && (
        <div className="absolute bottom-8 left-3 z-[500] w-[min(18.5rem,calc(100%-1.5rem))] rounded-xl bg-white/95 p-3 shadow-lg ring-1 ring-slate-200/80 dark:bg-slate-900/95 dark:ring-slate-700">
          <div className="flex items-start gap-2">
            <span
              className="mt-1 h-2.5 w-2.5 shrink-0 rounded-full border border-white shadow-sm"
              style={{ backgroundColor: safeColor(card.color) }}
            />
            <div className="min-w-0 flex-1">
              {card.kind && (
                <p className="text-[11px] font-semibold uppercase tracking-wide text-slate-500 dark:text-slate-400">{card.kind}</p>
              )}
              <p className="truncate text-sm font-semibold text-slate-900 dark:text-white">{cardTitle}</p>
              {cardDetail && <p className="mt-1 text-xs leading-5 text-slate-600 dark:text-slate-300">{cardDetail}</p>}
            </div>
            <button
              type="button"
              className="flex h-7 w-7 shrink-0 items-center justify-center rounded-md text-slate-500 hover:bg-slate-100 hover:text-slate-800 dark:hover:bg-slate-800 dark:hover:text-slate-100"
              aria-label="Close map details"
              onClick={() => setActiveMarker(null)}
            >
              <X size={15} strokeWidth={2.2} />
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
