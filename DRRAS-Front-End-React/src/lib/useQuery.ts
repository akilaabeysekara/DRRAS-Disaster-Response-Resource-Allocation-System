import { useEffect, useState } from "react";
import { api } from "./api";

export function useQuery<T>(path: string | null) {
  const [loading, setLoading] = useState(Boolean(path));
  const [error, setError] = useState("");
  const [data, setData] = useState<T | null>(null);
  const [reloadKey, setReloadKey] = useState(0);

  useEffect(() => {
    if (!path) {
      setLoading(false);
      setError("");
      setData(null);
      return;
    }
    let active = true;
    setLoading(true);
    setError("");
    api<T>(path)
      .then((result) => {
        if (active) {
          setData(result);
        }
      })
      .catch((reason: unknown) => {
        if (active) {
          setData(null);
          setError(reason instanceof Error ? reason.message : "Request failed");
        }
      })
      .finally(() => {
        if (active) {
          setLoading(false);
        }
      });
    return () => {
      active = false;
    };
  }, [path, reloadKey]);

  return {
    loading,
    error,
    data,
    reload: () => setReloadKey((value) => value + 1),
  };
}
