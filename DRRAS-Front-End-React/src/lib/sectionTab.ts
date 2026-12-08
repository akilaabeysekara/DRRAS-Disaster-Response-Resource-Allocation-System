import { useSearchParams } from "react-router-dom";

export function useSectionTab<T extends string>(allowed: readonly T[], fallback: T): [T, (next: T) => void] {
  const [params, setParams] = useSearchParams();
  const requested = params.get("tab");
  const value = allowed.includes(requested as T) ? (requested as T) : fallback;

  function setValue(next: T) {
    const query = new URLSearchParams(params);
    query.set("tab", next);
    setParams(query, { replace: true });
  }

  return [value, setValue];
}
