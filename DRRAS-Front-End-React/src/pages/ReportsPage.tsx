import { useState } from "react";
import { buttonClass, Feedback, Field, IdSelect, inputClass, Panel, RecordList, SectionTabs } from "../components/ui/FormBits";
import { PageLayout } from "../layouts/PageLayout";
import { useAnnounce } from "../lib/alerts";
import { api } from "../lib/api";
import { rowsOf } from "../lib/records";
import { useSectionTab } from "../lib/sectionTab";
import { useFeedback } from "../lib/useFeedback";
import { useQuery } from "../lib/useQuery";

type Disaster = { id: string; disasterType: string; description: string; status?: string };
type Report = {
  disasterEventId: string;
  declaredHeadcount: number;
  registeredIndividuals: number;
  familyHouseholds: number;
  singlePersonHouseholds: number;
  children: number;
  dependants: number;
  residents: number;
  nonResidents: number;
  unknownResidency: number;
  verifiedIdentities: number;
  pendingIdentities: number;
  verifiedHouseholds: number;
  pendingHouseholds: number;
  exactLocations: number;
  approximateLocations: number;
  unknownLocations: number;
  disasterAreaLocations: number;
  delivered: { resourceName?: string; quantity: number }[];
  writtenOff: { resourceName?: string; quantity: number }[];
};

const reportTabs = ["report", "totals"] as const;

export default function ReportsPage() {
  const [tab, setTab] = useSectionTab(reportTabs, "report");
  const disasters = useQuery<Disaster[]>("/api/v1/disaster-events");
  const feedback = useFeedback();
  const [disasterId, setDisasterId] = useState("");
  const [report, setReport] = useState<Report | null>(null);
  useAnnounce(disasters.error);

  async function loadReport() {
    await feedback.run(async () => {
      setReport(await api<Report>(`/api/v1/reports/disasters/${disasterId}`));
      setTab("totals");
      return "Assistance report loaded from recorded data.";
    });
  }

  const figures: [string, number][] = report
    ? [
        ["Declared headcount", report.declaredHeadcount],
        ["Registered people", report.registeredIndividuals],
        ["Family households", report.familyHouseholds],
        ["Single-person households", report.singlePersonHouseholds],
        ["Children", report.children],
        ["Dependants", report.dependants],
        ["Residents", report.residents],
        ["Non-residents", report.nonResidents],
        ["Unknown residency", report.unknownResidency],
        ["Verified identities", report.verifiedIdentities],
        ["Pending identities", report.pendingIdentities],
        ["Verified households", report.verifiedHouseholds],
        ["Pending households", report.pendingHouseholds],
        ["Exact locations", report.exactLocations],
        ["Approximate locations", report.approximateLocations],
        ["Unknown locations", report.unknownLocations],
        ["Disaster-area locations", report.disasterAreaLocations],
      ]
    : [];

  return (
    <PageLayout>
      <SectionTabs
        label="Report sections"
        value={tab}
        onChange={setTab}
        tabs={[
          { id: "report", label: "Report" },
          { id: "totals", label: "Totals" },
        ]}
      />
      {tab === "report" && (
      <Panel title="Disaster assistance report">
        <p className="text-sm text-slate-500">The report counts recorded people, households, locations, and aid. It does not change those records.</p>
        <Feedback message={feedback.message} error={feedback.error} />
        <div className="grid gap-3 md:grid-cols-[1fr_auto] md:items-end">
          <IdSelect
            label="Disaster"
            value={disasterId}
            onChange={setDisasterId}
            options={rowsOf(disasters.data).map((disaster) => ({
              id: disaster.id,
              label: `${disaster.disasterType} · ${disaster.status ?? "status not set"} · ${disaster.description}`,
            }))}
          />
          <button type="button" className={buttonClass} disabled={!disasterId || feedback.pending} onClick={loadReport}>Load report</button>
        </div>
        {disasters.error && <p className="text-sm text-red-600">{disasters.error}</p>}
      </Panel>
      )}
      {tab === "totals" && (
        <Panel title="Recorded totals">
          {!report && <p className="text-sm text-slate-500">Choose a disaster on Report and load it. The counts appear here.</p>}
          {report && (
          <>
          <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
            {figures.map(([label, value]) => (
              <div key={label} className="rounded-lg border border-slate-200 p-3 dark:border-slate-800">
                <p className="text-xs text-slate-500">{label}</p>
                <p className="text-2xl font-semibold">{value}</p>
              </div>
            ))}
          </div>
          <Field label="Delivered aid">
            <RecordList rows={(report.delivered ?? []).map((row, index) => ({
              id: `delivered-${index}`,
              title: row.resourceName || "Resource",
              detail: String(row.quantity),
              columns: [
                { label: "Resource", value: row.resourceName || "Resource" },
                { label: "Quantity", value: String(row.quantity) },
              ],
            }))} />
            {(report.delivered ?? []).length === 0 && <p className="text-sm text-slate-500">No delivered quantities are recorded.</p>}
          </Field>
          <Field label="Written off">
            {(report.writtenOff ?? []).length === 0
              ? <p className="text-sm text-slate-500">No written-off quantities are recorded.</p>
              : (
                <RecordList rows={report.writtenOff.map((row, index) => ({
                  id: `written-${index}`,
                  title: row.resourceName || "Resource",
                  detail: String(row.quantity),
                  columns: [
                    { label: "Resource", value: row.resourceName || "Resource" },
                    { label: "Quantity", value: String(row.quantity) },
                  ],
                }))} />
              )}
          </Field>
          <input className={inputClass} readOnly value={report.disasterEventId} aria-label="Disaster id" />
          </>
          )}
        </Panel>
      )}
    </PageLayout>
  );
}
