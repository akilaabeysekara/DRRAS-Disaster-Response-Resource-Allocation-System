import { useEffect, useRef } from "react";
import L from "leaflet";
import "leaflet/dist/leaflet.css";

export type MapMarker = {
  id: string;
  latitude: number;
  longitude: number;
  color: string;
  label: string;
  polygon?: string | null;
};

type LeafletMapProps = {
  markers: MapMarker[];
  selected?: { latitude: number; longitude: number } | null;
  onSelect?: (latitude: number, longitude: number) => void;
  className?: string;
};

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
    const group = L.layerGroup();
    markers.forEach((marker) => {
      const polygon = parsePolygon(marker.polygon);
      if (polygon) {
        L.geoJSON(polygon, {
          style: { color: marker.color, weight: 2, fillOpacity: 0.15 },
        }).bindTooltip(marker.label).addTo(group);
      }
      if (Number.isFinite(marker.latitude) && Number.isFinite(marker.longitude)) {
        L.circleMarker([marker.latitude, marker.longitude], {
          radius: 8,
          color: marker.color,
          fillColor: marker.color,
          fillOpacity: 0.85,
        }).bindTooltip(marker.label).addTo(group);
      }
    });
    if (selected && Number.isFinite(selected.latitude) && Number.isFinite(selected.longitude)) {
      L.circleMarker([selected.latitude, selected.longitude], {
        radius: 10,
        color: "#2563eb",
        fillColor: "#2563eb",
        fillOpacity: 0.9,
      }).bindTooltip("Selected location").addTo(group);
    }
    group.addTo(map);
    layerRef.current = group;
  }, [markers, selected]);

  return (
    <div
      ref={elementRef}
      className={`${className} w-full overflow-hidden rounded-2xl`}
      style={{ position: "relative", zIndex: 0, isolation: "isolate" }}
    />
  );
}
