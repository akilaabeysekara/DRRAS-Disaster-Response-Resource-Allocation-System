import { useState } from "react";
import { useAuth } from "../context/AuthContext";
import {
  defaultMapLayerState,
  mapLayersForRole,
  type MapLayerId,
} from "../components/map/mapLayers";
import type { Role } from "./session";

export function useMapLayers(available: readonly MapLayerId[]) {
  const { session } = useAuth();
  const role: Role | null = session?.role ?? null;
  const visibleLayers = mapLayersForRole(role, available);
  const defaults = defaultMapLayerState(role);
  const [manual, setManual] = useState<{
    role: Role | null;
    enabled: Record<MapLayerId, boolean>;
  } | null>(null);
  const enabled = manual?.role === role ? manual.enabled : defaults;

  function toggleLayer(id: string) {
    const layer = id as MapLayerId;
    if (!visibleLayers.includes(layer)) {
      return;
    }
    setManual({
      role,
      enabled: {
        ...defaults,
        ...enabled,
        [layer]: !enabled[layer],
      },
    });
  }

  return { enabled, visibleLayers, toggleLayer, role };
}
