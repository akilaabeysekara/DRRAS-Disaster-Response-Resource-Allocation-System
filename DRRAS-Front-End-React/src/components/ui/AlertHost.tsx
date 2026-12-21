import { useEffect, useState } from "react";
import { ALERT_DURATION_MS, subscribeAlerts, type AlertItem } from "../../lib/alerts";

export default function AlertHost() {
  const [items, setItems] = useState<AlertItem[]>([]);

  useEffect(() => {
    const timers = new Set<number>();
    const unsubscribe = subscribeAlerts((item) => {
      setItems((current) => [...current.slice(-4), item]);
      const timer = window.setTimeout(() => {
        timers.delete(timer);
        setItems((current) => current.filter((entry) => entry.id !== item.id));
      }, ALERT_DURATION_MS);
      timers.add(timer);
    });
    return () => {
      unsubscribe();
      timers.forEach((timer) => window.clearTimeout(timer));
    };
  }, []);

  if (items.length === 0) {
    return null;
  }

  return (
    <div className="pointer-events-none fixed inset-x-0 top-20 z-[80] flex flex-col items-center gap-2 px-4">
      {items.map((item) => {
        const failure = item.kind === "error";
        return (
          <div
            key={item.id}
            role="alert"
            className={`pointer-events-auto flex w-full max-w-xl items-start justify-between gap-3 rounded-xl border px-4 py-3 text-sm shadow-lg ${
              failure
                ? "border-red-300 bg-red-50 text-red-800 dark:border-red-800 dark:bg-red-950 dark:text-red-100"
                : "border-emerald-300 bg-emerald-50 text-emerald-900 dark:border-emerald-800 dark:bg-emerald-950 dark:text-emerald-100"
            }`}
          >
            <p>{item.text}</p>
            <button
              type="button"
              className="shrink-0 rounded px-1 text-xs font-semibold uppercase tracking-wide opacity-70 hover:opacity-100"
              onClick={() => setItems((current) => current.filter((entry) => entry.id !== item.id))}
            >
              Close
            </button>
          </div>
        );
      })}
    </div>
  );
}
