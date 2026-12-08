import { Link } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";
import { isStaff } from "../../lib/roles";

type Task = { title: string; text: string; to: string };

const officerTasks: Task[] = [
  { title: "Request queue", text: "Status, team, people, and location history.", to: "/victim-requests?tab=queue" },
  { title: "Disasters and zones", text: "Status, vulnerability, and risk history.", to: "/operations?tab=disasters" },
  { title: "People", text: "Households, identity, and residency.", to: "/operations?tab=people" },
  { title: "Rescue", text: "Teams, missions, and field updates.", to: "/operations?tab=rescue" },
  { title: "Shelters", text: "Status, check-in, transfer, and stay history.", to: "/operations?tab=shelters" },
  { title: "Stock holds", text: "Reserve, allocate, or release a quantity.", to: "/resources?tab=holds" },
  { title: "Aid handover", text: "Packages, dispatch, and what was received.", to: "/aid?tab=accountability" },
  { title: "Decisions", text: "Risk, priority, and shortages.", to: "/decision-support" },
  { title: "Reports", text: "One disaster, end to end.", to: "/reports" },
];

function TaskGrid({ tasks }: { tasks: Task[] }) {
  return (
    <div className="grid gap-3 sm:grid-cols-2 xl:grid-cols-3">
      {tasks.map((task) => (
        <Link
          key={task.to + task.title}
          to={task.to}
          className="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm transition hover:border-sky-300 dark:border-slate-800 dark:bg-slate-900 dark:hover:border-sky-700"
        >
          <p className="text-sm font-semibold text-slate-900 dark:text-white">{task.title}</p>
          <p className="mt-1 text-sm leading-5 text-slate-500 dark:text-slate-400">{task.text}</p>
        </Link>
      ))}
    </div>
  );
}

export default function RoleDesk() {
  const { session } = useAuth();

  if (!isStaff(session?.role)) {
    return null;
  }

  return (
    <section className="space-y-3">
      <TaskGrid tasks={officerTasks} />
    </section>
  );
}
