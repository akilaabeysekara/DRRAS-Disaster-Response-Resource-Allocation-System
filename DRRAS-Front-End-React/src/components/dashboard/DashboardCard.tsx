import type { ReactNode } from "react";

type DashboardCardProps = {
  title: string;
  icon: ReactNode;
  children: ReactNode;
  className?: string;
};

function DashboardCard({
  title,
  icon,
  children,
  className = "",
}: DashboardCardProps) {
  return (
    <section
      className={`
        flex
        h-full
        min-h-0
        flex-col
        overflow-hidden
        rounded-2xl
        border
        border-slate-200
        bg-white
        shadow-sm

        dark:border-slate-800
        dark:bg-slate-900

        ${className}
      `}
    >
      {/* Header */}
      <div className="shrink-0 px-5 pt-5 sm:px-6 sm:pt-6">
        <div className="flex items-center gap-2.5">
          <span className="text-slate-500 dark:text-slate-400">
            {icon}
          </span>

          <h2 className="text-sm font-semibold tracking-wide text-slate-700 dark:text-slate-300">
            {title}
          </h2>
        </div>

        <div className="mt-4 border-t border-slate-200 dark:border-slate-700" />
      </div>

      {/* Content */}
      <div className="flex min-h-0 flex-1 flex-col px-5 pb-5 pt-4 sm:px-6 sm:pb-6">
        {children}
      </div>
    </section>
  );
}

export default DashboardCard;