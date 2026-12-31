import { useState } from "react";
import { AsyncNotice, buttonClass, Field, IdSelect, inputClass, Panel, RecordList, SectionTabs } from "../components/ui/FormBits";
import { PageLayout } from "../layouts/PageLayout";
import { useAuth } from "../context/AuthContext";
import { useAnnounce } from "../lib/alerts";
import { api } from "../lib/api";
import { isStaff } from "../lib/roles";
import { useSectionTab } from "../lib/sectionTab";
import { useQuery } from "../lib/useQuery";

type Risk = { zoneId: string; zoneName: string; effectiveLevel: string; calculatedScore?: number; weatherNote?: string; limitations?: string[] };
type Priority = { victimRequestId: string; priorityLevel: string; severityScore?: number; condition: string; numberOfPeople: number; district?: string };
type Shortage = { groups: { resourceType: string; district?: string; freeQuantity: number; openRequestCount: number; comparison?: string }[]; limitations?: string[] };
type Advice = { victimRequestId: string; candidates: { kind: string; label: string; distanceKm?: number; suggestedQuantity?: number; freeBeds?: number }[]; limitations?: string[] };

const decisionTabs = ["risk", "priority", "shortages", "allocation", "assistant"] as const;

export default function DecisionSupport() {
  const { session } = useAuth();
  const staff = isStaff(session?.role);
  const [tab, setTab] = useSectionTab(decisionTabs, "risk");
  const [requestId, setRequestId] = useState("");
  const [disasterEventId, setDisasterEventId] = useState("");
  const [question, setQuestion] = useState("");
  const [answer, setAnswer] = useState("");
  const filter = disasterEventId ? `?disasterEventId=${encodeURIComponent(disasterEventId)}` : "";
  const disasters = useQuery<{ id: string; disasterType: string; description: string; status?: string }[]>(staff ? "/api/v1/disaster-events" : null);
  const risks = useQuery<Risk[]>(staff ? `/api/v1/decision-support/risks${filter}` : null);
  const priorities = useQuery<Priority[]>(staff ? `/api/v1/decision-support/priorities${filter}` : null);
  const shortages = useQuery<Shortage>(staff ? `/api/v1/decision-support/shortages${filter}` : null);
  const [advice, setAdvice] = useState<Advice | null>(null);
  const [adviceError, setAdviceError] = useState("");
  const [loadingAdvice, setLoadingAdvice] = useState(false);
  useAnnounce(adviceError);

  async function loadAdvice() {
    setAdviceError("");
    setLoadingAdvice(true);
    try {
      setAdvice(await api<Advice>(`/api/v1/decision-support/allocations?victimRequestId=${encodeURIComponent(requestId)}`));
    } catch (reason) {
      setAdvice(null);
      setAdviceError(reason instanceof Error ? reason.message : "Advice failed");
    } finally {
      setLoadingAdvice(false);
    }
  }

  return (
    <PageLayout>
      {staff && (
        <SectionTabs
          label="Decision sections"
          value={tab}
          onChange={setTab}
          tabs={[
            { id: "risk", label: "Risk" },
            { id: "priority", label: "Priority" },
            { id: "shortages", label: "Shortages" },
            { id: "allocation", label: "Allocation" },
            { id: "assistant", label: "Assistant" },
          ]}
        />
      )}
      <Panel title="Advisory decision support">
        <p className="text-sm text-slate-600 dark:text-slate-300">
          These results explain recorded DRRAS data. They do not register victims, reserve stock, change inventory, approve aid, or start a rescue. A signed-in officer confirms every operational step on the other screens.
        </p>
        {staff && (
          <IdSelect
            label="Limit to one disaster"
            required={false}
            value={disasterEventId}
            onChange={setDisasterEventId}
            options={(disasters.data ?? []).map((row) => ({
              id: row.id,
              label: `${row.disasterType} · ${row.description || row.status || "disaster"}`,
              fields: [
                { label: "Id", value: row.id },
                { label: "Type", value: row.disasterType },
                { label: "Status", value: row.status ?? "" },
                { label: "Description", value: row.description },
              ],
            }))}
          />
        )}
        {!staff && <p className="text-sm text-slate-500">Sign in as an officer or administrator to load risk, priority, shortage, and allocation advice. The assistant chat uses the same recorded data after any sign-in.</p>}
      </Panel>
      {staff && (
        <>
          {tab === "risk" && (
          <Panel title="Disaster risk">
            <AsyncNotice loading={risks.loading} error={risks.error} empty={(risks.data ?? []).length === 0} emptyText="No zone risk assessments are available.">
              <RecordList rows={(risks.data ?? []).map((row) => ({
                id: row.zoneId,
                title: `${row.zoneName} · ${row.effectiveLevel}`,
                detail: `Score ${row.calculatedScore ?? "not calculated"}${row.weatherNote ? ` · ${row.weatherNote}` : ""}`,
                columns: [
                  { label: "Zone", value: row.zoneName },
                  { label: "Risk", value: row.effectiveLevel },
                  { label: "Score", value: row.calculatedScore != null ? String(row.calculatedScore) : "-" },
                  { label: "Weather", value: row.weatherNote || "-" },
                  { label: "Zone id", value: row.zoneId },
                ],
              }))} />
            </AsyncNotice>
          </Panel>
          )}
          {tab === "priority" && (
          <Panel title="Request priority">
            <AsyncNotice loading={priorities.loading} error={priorities.error} empty={(priorities.data ?? []).length === 0} emptyText="No open requests are available to order.">
              <RecordList
                selectedId={requestId}
                onSelect={setRequestId}
                rows={(priorities.data ?? []).map((row) => ({
                  id: row.victimRequestId,
                  title: `${row.priorityLevel} · ${row.condition} · ${row.numberOfPeople} people`,
                  detail: row.district || "district not set",
                  columns: [
                    { label: "Priority", value: row.priorityLevel },
                    { label: "Condition", value: row.condition },
                    { label: "People", value: String(row.numberOfPeople) },
                    { label: "District", value: row.district || "-" },
                    { label: "Score", value: row.severityScore != null ? String(row.severityScore) : "-" },
                    { label: "Id", value: row.victimRequestId },
                  ],
                }))}
              />
            </AsyncNotice>
          </Panel>
          )}
          {tab === "shortages" && (
          <Panel title="Shortage hints">
            <AsyncNotice loading={shortages.loading} error={shortages.error} empty={(shortages.data?.groups ?? []).length === 0} emptyText="No shortage comparison is available.">
              <RecordList rows={(shortages.data?.groups ?? []).map((row, index) => ({
                id: `${row.resourceType}-${row.district ?? index}`,
                title: `${row.resourceType} · ${row.district || "all districts"}`,
                detail: `${row.freeQuantity} free · ${row.openRequestCount} open requests · ${row.comparison || "comparison recorded on the server"}`,
                columns: [
                  { label: "Resource", value: row.resourceType },
                  { label: "District", value: row.district || "All districts" },
                  { label: "Free", value: String(row.freeQuantity) },
                  { label: "Open requests", value: String(row.openRequestCount) },
                  { label: "Comparison", value: row.comparison || "Recorded on the server" },
                ],
              }))} />
            </AsyncNotice>
          </Panel>
          )}
          {tab === "allocation" && (
          <Panel title="Allocation advice">
            <div className="flex flex-wrap items-end gap-3">
              <IdSelect
                label="Victim request"
                required={false}
                value={requestId}
                onChange={setRequestId}
                options={(priorities.data ?? []).map((row) => ({
                  id: row.victimRequestId,
                  label: `${row.priorityLevel} · ${row.condition} · ${row.numberOfPeople} people`,
                  fields: [
                    { label: "Id", value: row.victimRequestId },
                    { label: "Condition", value: row.condition },
                    { label: "People", value: String(row.numberOfPeople) },
                    { label: "District", value: row.district ?? "" },
                  ],
                }))}
              />
              <button type="button" className={buttonClass} disabled={!requestId || loadingAdvice} onClick={loadAdvice}>
                {loadingAdvice ? "Loading…" : "Show advice"}
              </button>
            </div>
            {adviceError && <p className="text-sm text-red-600">{adviceError}</p>}
            {advice && (
              <AsyncNotice loading={false} error="" empty={advice.candidates.length === 0} emptyText="No allocation candidate was found. Nothing was reserved.">
                <RecordList rows={advice.candidates.map((row, index) => ({
                  id: `${row.kind}-${index}`,
                  title: `${row.kind} · ${row.label}`,
                  detail: `Distance ${row.distanceKm ?? "n/a"} km · suggested ${row.suggestedQuantity ?? "n/a"} · free beds ${row.freeBeds ?? "n/a"}`,
                  columns: [
                    { label: "Kind", value: row.kind },
                    { label: "Name", value: row.label },
                    { label: "Distance km", value: row.distanceKm != null ? String(row.distanceKm) : "-" },
                    { label: "Suggested", value: row.suggestedQuantity != null ? String(row.suggestedQuantity) : "-" },
                    { label: "Free beds", value: row.freeBeds != null ? String(row.freeBeds) : "-" },
                  ],
                }))} />
              </AsyncNotice>
            )}
          </Panel>
          )}
          {tab === "assistant" && (
          <Panel title="Recorded assistant">
            <p className="text-sm text-slate-500">This calls decision-support assist. It explains recorded data and does not reserve, allocate, or approve anything.</p>
            <div className="flex flex-wrap items-end gap-3">
              <Field label="Question">
                <input className={inputClass} value={question} onChange={(event) => setQuestion(event.target.value)} />
              </Field>
              <button
                type="button"
                className={buttonClass}
                disabled={!question.trim() || loadingAdvice}
                onClick={() => {
                  setLoadingAdvice(true);
                  setAdviceError("");
                  api<{ answer?: string }>("/api/v1/decision-support/assist", {
                    method: "POST",
                    body: JSON.stringify({ message: question }),
                  })
                    .then((data) => setAnswer(data.answer?.trim() || "No recorded answer was returned."))
                    .catch((reason: unknown) => setAdviceError(reason instanceof Error ? reason.message : "Assistant failed"))
                    .finally(() => setLoadingAdvice(false));
                }}
              >
                Ask
              </button>
            </div>
            {answer && <p className="text-sm text-slate-700 dark:text-slate-200">{answer}</p>}
          </Panel>
          )}
        </>
      )}
    </PageLayout>
  );
}
