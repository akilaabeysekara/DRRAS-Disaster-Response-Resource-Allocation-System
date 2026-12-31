import type { ReactNode } from "react";

/** Shared module page body: full content width, consistent section gaps, and a flexible height. */
export function PageLayout({ children, className = "" }: { children: ReactNode; className?: string }) {
  return <div className={`flex w-full min-w-0 flex-1 flex-col gap-4 ${className}`.trim()}>{children}</div>;
}
