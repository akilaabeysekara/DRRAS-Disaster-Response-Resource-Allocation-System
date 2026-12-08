import { useEffect, useRef } from "react";
import L from "leaflet";
import "leaflet/dist/leaflet.css";

export type MapMarker = {
  id: string;
  latitude: number;
  longitude: number;
  color: string;
  label: string;
  title?: string;
  detail?: string;
  polygon?: string | null;
};

type LeafletMapProps = {
  markers: MapMarker[];
  selected?: { latitude: number; longitude: number } | null;
  onSelect?: (latitude: number, longitude: number) => void;
  className?: string;
};

function escapeHtml(value: string): string {
  return value
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;");
}

function safeColor(color: string): string {
  return /^#[0-9a-fA-F]{3,8}$/.test(color) ? color : "#64748b";
}

function popupHtml(marker: MapMarker): string {
  const title = marker.title?.trim() || marker.label;
  const detail = marker.detail?.trim();
  const body = detail
    ? `<strong class="drras-map-popup-title">${escapeHtml(title)}</strong><p class="drras-map-popup-detail">${escapeHtml(detail)}</p>`
    : `<p class="drras-map-popup-detail">${escapeHtml(title)}</p>`;
  return `<div class="drras-map-popup">${body}</div>`;
}

function dotIcon(color: string): L.DivIcon {
  const size = 18;
  return L.divIcon({
    className: "drras-map-dot",
    html: `<span style="background:${safeColor(color)}"></span>`,
    iconSize: [size, size],
    iconAnchor: [size / 2, size / 2],
    popupAnchor: [0, -12],
  });
}

function bindDescription(layer: L.Layer, marker: MapMarker) {
  layer.bindPopup(popupHtml(marker), { maxWidth: 280, closeButton: true, autoPan: true });
}

function openOnClick(element: Element | null | undefined, layer: L.Layer) {
  element?.addEventListener("click", (event) => {
    event.stopPropagation();
    layer.openPopup();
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

export default function LeafletMap({
  markers,
  selected,
  onSelect,
  className = "h-[420px]",
}: LeafletMapProps) {
  const elementRef = useRef<HTMLDivElement | null>(null);
  const mapRef = useRef<L.Map | null>(null);
  const layerRef = useRef<L.LayerGroup | null>(null);

  useEffect(() => {
    if (!elementRef.current || mapRef.current) {
      return;
    }
    const element = elementRef.current;
    const map = L.map(element).setView([7.8731, 80.7718], 7);
    L.tileLayer("https://tile.openstreetmap.org/{z}/{x}/{y}.png", {
      attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
      referrerPolicy: "strict-origin-when-cross-origin",
    }).addTo(map);
    mapRef.current = map;
    const observer = new ResizeObserver(() => {
      map.invalidateSize();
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
    if (!map || !onSelect) {
      return;
    }
    const handler = (event: L.LeafletMouseEvent) => {
      onSelect(event.latlng.lat, event.latlng.lng);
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
    const clickables: Array<{ element: () => Element | null | undefined; layer: L.Layer }> = [];
    markers.forEach((marker) => {
      if (!Number.isFinite(marker.latitude) || !Number.isFinite(marker.longitude)) {
        return;
      }
      const polygon = parsePolygon(marker.polygon);
      if (polygon) {
        const shape = L.geoJSON(polygon, {
          style: {
            color: safeColor(marker.color),
            weight: 2,
            fillColor: safeColor(marker.color),
            fillOpacity: 0.18,
          },
        });
        bindDescription(shape, marker);
        shape.addTo(dots);
        clickables.push({
          layer: shape,
          element: () => {
            let found: Element | null = null;
            shape.eachLayer((path) => {
              found = found ?? (path as L.Path).getElement?.() ?? null;
            });
            return found;
          },
        });
      }
      const point = L.marker([marker.latitude, marker.longitude], {
        icon: dotIcon(marker.color),
        keyboard: true,
        title: marker.title?.trim() || marker.label,
      });
      bindDescription(point, marker);
      point.addTo(dots);
      clickables.push({ layer: point, element: () => point.getElement() });
    });
    if (selected && Number.isFinite(selected.latitude) && Number.isFinite(selected.longitude)) {
      const pin = L.circleMarker([selected.latitude, selected.longitude], {
        radius: 7,
        color: "#1d4ed8",
        weight: 2,
        fillColor: "#60a5fa",
        fillOpacity: 0.35,
      });
      pin.bindPopup(
        `<div class="drras-map-popup"><strong class="drras-map-popup-title">Selected point</strong><p class="drras-map-popup-detail">Latitude ${selected.latitude.toFixed(5)}, longitude ${selected.longitude.toFixed(5)}.</p></div>`,
        { maxWidth: 280 },
      );
      pin.addTo(dots);
      clickables.push({ layer: pin, element: () => pin.getElement() });
    }
    dots.addTo(map);
    clickables.forEach(({ element, layer }) => openOnClick(element(), layer));
    layerRef.current = dots;
  }, [markers, selected]);

  return (
    <div
      ref={elementRef}
      className={`${className} w-full overflow-hidden rounded-2xl`}
      style={{ position: "relative", zIndex: 0, isolation: "isolate" }}
    />
  );
}
