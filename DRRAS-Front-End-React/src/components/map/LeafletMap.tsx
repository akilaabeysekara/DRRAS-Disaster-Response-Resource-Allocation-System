import { useEffect, useRef, useState, type ReactNode } from "react";
import { createPortal } from "react-dom";
import L from "leaflet";
import { LocateFixed, Minus, Plus } from "lucide-react";
import "leaflet/dist/leaflet.css";
import { announce } from "../../lib/alerts";
import { readCurrentDeviceLocation } from "../../lib/deviceLocation";
import type { MapEntityType } from "../../lib/mapFeature";
import MapFeatureDialog from "./MapFeatureDialog";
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
  entityType?: MapEntityType;
  entityId?: string;
  district?: string;
  province?: string;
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

const popupPointer = 28;
const popupEdge = 8;
const popupMarkerRoom = 28;

function popupMaxHeight(map: L.Map): number {
  return Math.max(140, Math.min(352, map.getSize().y - popupPointer - popupMarkerRoom - popupEdge * 2));
}

function popupMaxWidth(map: L.Map): number {
  return Math.max(200, Math.min(360, map.getSize().x - popupEdge * 2));
}

function fitPopupToMap(map: L.Map, popupHost: HTMLElement) {
  popupHost.style.setProperty("--drras-popup-max-h", `${popupMaxHeight(map)}px`);
  popupHost.style.setProperty("--drras-popup-max-w", `${popupMaxWidth(map)}px`);
}

function keepSelectedPointVisible(map: L.Map, latLng: L.LatLng, popupHost: HTMLElement, animate: boolean) {
  fitPopupToMap(map, popupHost);
  const mapSize = map.getSize();
  const popup = popupHost.closest(".leaflet-popup") ?? popupHost;
  const popupRect = popup.getBoundingClientRect();
  const popupHeight = Math.ceil(popupRect.height) || popupMaxHeight(map);
  const popupWidth = Math.ceil(popupRect.width) || popupMaxWidth(map);
  const topPad = Math.min(
    popupHeight + popupPointer + popupEdge,
    Math.max(popupMarkerRoom, mapSize.y - popupMarkerRoom),
  );
  const sidePad = Math.min(
    Math.ceil(popupWidth / 2) + popupEdge,
    Math.max(popupEdge, Math.floor(mapSize.x / 2) - 4),
  );
  map.panInside(latLng, {
    paddingTopLeft: L.point(sidePad, topPad),
    paddingBottomRight: L.point(sidePad, popupMarkerRoom),
    animate,
  });
}

function revealPopup(map: L.Map, popup: L.Popup, latLng: L.LatLng, popupHost: HTMLElement, animate: boolean) {
  fitPopupToMap(map, popupHost);
  popup.update();
  keepSelectedPointVisible(map, latLng, popupHost, animate);
}

function movePopupTo(popup: L.Popup, latLng: L.LatLng, animate: boolean) {
  const element = popup.getElement();
  if (animate && element) {
    element.classList.add("drras-map-popup-moving");
  }
  popup.setLatLng(latLng);
  popup.update();
  if (element) {
    window.setTimeout(() => {
      element.classList.remove("drras-map-popup-moving");
    }, 240);
  }
}

function pinOverlayToMap(map: L.Map, node: HTMLElement) {
  const pane = map.getPane("mapPane");
  if (!pane) {
    return;
  }
  const size = map.getSize();
  node.style.width = `${size.x}px`;
  node.style.height = `${size.y}px`;
  L.DomUtil.setPosition(node, L.DomUtil.getPosition(pane).multiplyBy(-1));
}

function MapOverlay({
  map,
  children,
}: {
  map: L.Map | null;
  children: ReactNode;
}) {
  const overlayRef = useRef<HTMLDivElement | null>(null);
  const pane = map?.getPane("mapPane") ?? null;

  useEffect(() => {
    const node = overlayRef.current;
    if (!map || !node) {
      return;
    }
    const sync = () => pinOverlayToMap(map, node);
    sync();
    L.DomEvent.disableClickPropagation(node);
    L.DomEvent.disableScrollPropagation(node);
    map.on("move zoom viewreset resize zoomanim", sync);
    return () => {
      map.off("move zoom viewreset resize zoomanim", sync);
    };
  }, [map, pane]);

  if (!pane) {
    return null;
  }
  return createPortal(
    <div ref={overlayRef} className="drras-map-overlay">
      {children}
    </div>,
    pane,
  );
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
  const popupRef = useRef<L.Popup | null>(null);
  const [popupHost] = useState(() => {
    const node = document.createElement("div");
    node.className = "drras-map-popup-host";
    return node;
  });
  const [mapReady, setMapReady] = useState(false);
  const [activeMarker, setActiveMarker] = useState<MapMarker | null>(null);
  const [userPoint, setUserPoint] = useState<{ latitude: number; longitude: number } | null>(null);
  const [locating, setLocating] = useState(false);
  const [legendOpen, setLegendOpen] = useState(true);
  const userMovedRef = useRef(false);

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
    setMapReady(true);
    let fitting = false;
    const markMoved = () => {
      if (!fitting) {
        userMovedRef.current = true;
      }
    };
    map.on("zoomstart", markMoved);
    map.on("dragstart", markMoved);
    const showDefaultIsland = () => {
      fitting = true;
      map.invalidateSize();
      if (!userMovedRef.current && !popupRef.current && element.clientWidth > 0 && element.clientHeight > 0) {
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
      popupRef.current?.remove();
      popupRef.current = null;
      map.remove();
      mapRef.current = null;
      setMapReady(false);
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
  }, [onSelect, mapReady]);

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
        zIndexOffset: isActive ? 1000 : 0,
      });
      point.on("click", (event) => {
        L.DomEvent.stopPropagation(event);
        setActiveMarker(marker);
      });
      point.on("add", () => {
        point.getElement()?.setAttribute("aria-pressed", isActive ? "true" : "false");
      });
      point.addTo(dots);
    });
    if (selected && Number.isFinite(selected.latitude) && Number.isFinite(selected.longitude)) {
      const pinActive = activeMarker?.id === "selected-point";
      const pin = L.circleMarker([selected.latitude, selected.longitude], {
        radius: pinActive ? 11 : 8,
        color: "#1d4ed8",
        weight: pinActive ? 4 : 2,
        fillColor: "#60a5fa",
        fillOpacity: pinActive ? 0.75 : 0.45,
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
  }, [markers, selected, activeMarker?.id, mapReady]);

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
  }, [userPoint, mapReady]);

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

  useEffect(() => {
    const map = mapRef.current;
    if (!mapReady || !map) {
      return;
    }
    if (!card) {
      popupRef.current?.remove();
      popupRef.current = null;
      return;
    }
    const latLng = L.latLng(card.latitude, card.longitude);
    fitPopupToMap(map, popupHost);
    map.getContainer().closest(".drras-map-shell")?.scrollIntoView({ block: "nearest", inline: "nearest" });
    const reveal = (animate: boolean) => {
      const popup = popupRef.current;
      if (popup) {
        revealPopup(map, popup, latLng, popupHost, animate);
      }
    };
    if (popupRef.current) {
      popupRef.current.setContent(popupHost);
      movePopupTo(popupRef.current, latLng, true);
      userMovedRef.current = true;
    } else {
      const popup = L.popup({
        className: "drras-map-popup",
        closeButton: false,
        autoPan: true,
        autoPanPaddingTopLeft: L.point(popupEdge, popupPointer + popupEdge),
        autoPanPaddingBottomRight: L.point(popupEdge, popupMarkerRoom),
        maxWidth: popupMaxWidth(map),
        minWidth: 200,
        offset: L.point(0, -12),
        closeOnClick: false,
        autoClose: false,
        keepInView: false,
      })
        .setLatLng(latLng)
        .setContent(popupHost)
        .openOn(map);
      popupRef.current = popup;
      userMovedRef.current = true;
    }
    reveal(true);
    const frame = window.requestAnimationFrame(() => reveal(false));
    const afterLayout = window.setTimeout(() => reveal(false), 80);
    const afterDetails = window.setTimeout(() => reveal(false), 360);
    return () => {
      window.cancelAnimationFrame(frame);
      window.clearTimeout(afterLayout);
      window.clearTimeout(afterDetails);
    };
  }, [card, mapReady, popupHost]);

  useEffect(() => {
    const map = mapRef.current;
    if (!mapReady || !map || !card) {
      return;
    }
    const stopMoveTransition = () => {
      popupRef.current?.getElement()?.classList.remove("drras-map-popup-moving");
    };
    const keepVisible = () => {
      const popup = popupRef.current;
      if (!popup) {
        return;
      }
      stopMoveTransition();
      revealPopup(map, popup, L.latLng(card.latitude, card.longitude), popupHost, true);
      window.requestAnimationFrame(() => {
        revealPopup(map, popup, L.latLng(card.latitude, card.longitude), popupHost, false);
      });
    };
    map.on("zoomstart", stopMoveTransition);
    map.on("movestart", stopMoveTransition);
    map.on("zoomend", keepVisible);
    map.on("resize", keepVisible);
    return () => {
      map.off("zoomstart", stopMoveTransition);
      map.off("movestart", stopMoveTransition);
      map.off("zoomend", keepVisible);
      map.off("resize", keepVisible);
    };
  }, [card, mapReady, popupHost]);

  useEffect(() => {
    return () => {
      popupRef.current?.remove();
      popupRef.current = null;
    };
  }, []);

  useEffect(() => {
    const observer = new ResizeObserver(() => {
      const map = mapRef.current;
      const popup = popupRef.current;
      if (!map || !popup) {
        return;
      }
      const latLng = popup.getLatLng();
      if (latLng) {
        revealPopup(map, popup, latLng, popupHost, false);
        window.requestAnimationFrame(() => {
          revealPopup(map, popup, latLng, popupHost, false);
        });
      }
    });
    observer.observe(popupHost);
    if (elementRef.current) {
      observer.observe(elementRef.current);
    }
    return () => observer.disconnect();
  }, [popupHost, mapReady]);

  const overlayMap = mapReady ? mapRef.current : null;

  return (
    <div className={`drras-map-shell relative w-full overflow-hidden ${className}`} style={{ isolation: "isolate" }}>
      <div
        ref={elementRef}
        className="absolute inset-0 h-full w-full"
        style={{ position: "absolute", zIndex: 0 }}
      />

      <MapOverlay map={overlayMap}>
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

        <div className="pointer-events-auto absolute right-3 top-3 z-[500] flex flex-col gap-2">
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

        {status && !card && (
          <p className="absolute bottom-8 left-1/2 z-[500] max-w-[min(22rem,calc(100%-1.5rem))] -translate-x-1/2 rounded-full bg-white/95 px-3 py-1.5 text-center text-xs font-medium text-slate-600 shadow-md ring-1 ring-slate-200/80 dark:bg-slate-900/95 dark:text-slate-300 dark:ring-slate-700">
            {status}
          </p>
        )}
      </MapOverlay>

      {card && createPortal(
        <MapFeatureDialog
          key={card.id}
          marker={card}
          color={card.color}
          fallbackTitle={cardTitle}
          fallbackDetail={cardDetail}
          onClose={() => setActiveMarker(null)}
        />,
        popupHost,
      )}
    </div>
  );
}
