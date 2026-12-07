import { Link } from "react-router-dom";
import { AsyncNotice } from "../ui/FormBits";
import { useAuth } from "../../context/AuthContext";
import { rowsOf } from "../../lib/records";
import { isAdmin } from "../../lib/roles";
import { useQuery } from "../../lib/useQuery";

type Row = { id: string; status?: string };
type UserRow = { id: string; active?: boolean; role: string };

function count(data: unknown): number {
  return rowsOf(data as Row[] | null).length;
}

export default function OperationsSummary() {
  const { session } = useAuth();
  const admin = isAdmin(session?.role);
  const requests = useQuery<Row[]>("/api/v1/victim-requests/open");
  const missions = useQuery<Row[]>("/api/v1/rescue-missions");
  const stock = useQuery<Row[]>("/api/v1/inventory/low-stock?threshold=10");
  const zones = useQuery<Row[]>("/api/v1/disaster-zones/high-risk");
  const distributions = useQuery<Row[]>("/api/v1/aid-distributions");
  const users = useQuery<UserRow[]>(admin ? "/api/v1/users" : null);

  const cards = [
    { label: "Open requests", value: count(requests.data), error: requests.error, loading: requests.loading, href: "/victim-requests" },
    { label: "Rescue missions", value: count(missions.data), error: missions.error, loading: missions.loading, href: "/operations?tab=rescue" },
    { label: "Low stock rows", value: count(stock.data), error: stock.error, loading: stock.loading, href: "/resources" },
    { label: "High-risk zones", value: count(zones.data), error: zones.error, loading: zones.loading, href: "/operations?tab=disasters" },
    { label: "Aid distributions", value: count(distributions.data), error: distributions.error, loading: distributions.loading, href: "/aid" },
  ];
  if (admin) {
    cards.push({
      label: "User accounts",
      value: count(users.data),
      error: users.error,
      loading: users.loading,
      href: "/users",
    });
  }

  return (
    <section className="grid gap-3 sm:grid-cols-2 xl:grid-cols-3">
      {cards.map((card) => (
        <Link key={card.label} to={card.href} className="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm transition hover:border-sky-300 dark:border-slate-800 dark:bg-slate-900 dark:hover:border-sky-700">
          <p className="text-xs font-semibold tracking-wide text-slate-500">{card.label}</p>
          <AsyncNotice loading={card.loading} error={card.error} empty={false} emptyText="">
            <p className="mt-2 text-3xl font-semibold text-slate-800 dark:text-slate-100">{card.value}</p>
          </AsyncNotice>
        </Link>
      ))}
    </section>
  );
}
