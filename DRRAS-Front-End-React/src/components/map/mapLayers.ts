export const mapLayerStyle = {
  disasters: { label: "Disasters", color: "#dc2626" },
  zones: { label: "Zones", color: "#eab308" },
  victims: { label: "Requests", color: "#ec4899" },
  shelters: { label: "Shelters", color: "#059669" },
  weather: { label: "Weather", color: "#2563eb" },
  inventory: { label: "Inventory", color: "#7c3aed" },
} as const;

export type MapLayerId = keyof typeof mapLayerStyle;

export type MapLegendItem = {
  id: string;
  label: string;
  color: string;
  enabled: boolean;
};

export const sriLankaBoundsQuery =
  "?minLatitude=5.9&maxLatitude=9.9&minLongitude=79.6&maxLongitude=81.9";

export const sriLankaMapBounds: [[number, number], [number, number]] = [
  [5.85, 79.52],
  [9.88, 81.95],
];

export function phrase(value: string | undefined, fallback: string): string {
  if (!value?.trim()) {
    return fallback;
  }
  return value.toLowerCase().replaceAll("_", " ");
}

export function titleCase(value: string | undefined, fallback: string): string {
  const text = phrase(value, fallback);
  return text.charAt(0).toUpperCase() + text.slice(1);
}

export function legendItems(
  ids: readonly MapLayerId[],
  enabled: Record<string, boolean>,
): MapLegendItem[] {
  return ids.map((id) => ({
    id,
    label: mapLayerStyle[id].label,
    color: mapLayerStyle[id].color,
    enabled: enabled[id] !== false,
  }));
}
