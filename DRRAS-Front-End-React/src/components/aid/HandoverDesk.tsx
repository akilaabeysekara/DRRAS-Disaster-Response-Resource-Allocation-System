import { useState, type FormEvent } from "react";
import { buttonClass, EnumSelect, Field, inputClass, textareaClass } from "../ui/FormBits";
import { api } from "../../lib/api";
import { acknowledgementType, handoverReason, label, remainderDisposition } from "../../lib/catalog";

export type HeldStock = {
  reservationId: string;
  quantity: number;
  status?: string;
  resourceName?: string;
};

type Draft = { delivered: string; remainder: string; reason: string };

export default function HandoverDesk({
  distributionId,
  holds,
  onDone,
}: {
  distributionId: string;
  holds: HeldStock[];
  onDone: (status: string) => void;
}) {
  const active = holds.filter((hold) => !hold.status || hold.status === "ACTIVE");
  const [acknowledgement, setAcknowledgement] = useState("RECIPIENT");
  const [note, setNote] = useState("");
  const [lines, setLines] = useState<Record<string, Draft>>(() => Object.fromEntries(active.map((hold) => [hold.reservationId, {
    delivered: String(hold.quantity),
    remainder: "RETURN_TO_STOCK",
    reason: "NONE",
  }])));
  const [error, setError] = useState("");
  const [pending, setPending] = useState(false);

  function draftFor(hold: HeldStock): Draft {
    return lines[hold.reservationId] ?? { delivered: String(hold.quantity), remainder: "RETURN_TO_STOCK", reason: "NONE" };
  }

  function update(id: string, patch: Partial<Draft>) {
    setLines((current) => ({ ...current, [id]: { ...draftFor({ reservationId: id, quantity: 0 }), ...current[id], ...patch } }));
  }

  async function confirm(event: FormEvent) {
    event.preventDefault();
    if (acknowledgement === "OFFICER_AUTHORIZED" && !note.trim()) {
      setError("An officer-authorized handover needs a reason.");
      return;
    }
    setPending(true);
    setError("");
    try {
      const body: {
        acknowledgement: string;
        reason?: string;
        lines?: { reservationId: string; deliveredQuantity: number; remainder?: string; reason: string }[];
      } = {
        acknowledgement,
        reason: note.trim() || undefined,
      };
      if (active.length > 0) {
        body.lines = active.map((hold) => {
          const draft = draftFor(hold);
          const delivered = Number(draft.delivered);
          return {
            reservationId: hold.reservationId,
            deliveredQuantity: delivered,
            remainder: delivered < hold.quantity ? draft.remainder : undefined,
            reason: draft.reason,
          };
        });
      }
      const updated = await api<{ id: string; status: string }>(`/api/v1/aid-distributions/${distributionId}/confirm`, {
        method: "POST",
        body: JSON.stringify(body),
      });
      onDone(updated.status);
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Handover failed");
    } finally {
      setPending(false);
    }
  }

  return (
    <form onSubmit={confirm} className="space-y-4 rounded-xl border border-slate-200 p-4 dark:border-slate-800">
      <div>
        <h3 className="text-sm font-semibold text-slate-900 dark:text-white">Confirm handover</h3>
        <p className="mt-1 text-sm text-slate-500">
          Delivered quantity plus the remainder must match the hold. Return puts the rest back in stock. Write off records it as lost.
        </p>
      </div>
      {error && <p className="text-sm text-red-600">{error}</p>}
      <div className="grid gap-3 md:grid-cols-2">
        <Field label="Who confirmed">
          <EnumSelect value={acknowledgement} values={acknowledgementType} onChange={setAcknowledgement} />
        </Field>
        <Field label={acknowledgement === "OFFICER_AUTHORIZED" ? "Officer reason" : "Note"}>
          <textarea className={textareaClass} value={note} required={acknowledgement === "OFFICER_AUTHORIZED"} onChange={(event) => setNote(event.target.value)} />
        </Field>
      </div>
      {active.length === 0 && (
        <p className="text-sm text-slate-500">No open holds were returned with this distribution. Confirming records a full handover.</p>
      )}
      {active.map((hold) => {
        const draft = draftFor(hold);
        const delivered = Number(draft.delivered);
        const partial = Number.isFinite(delivered) && delivered < hold.quantity;
        return (
          <div key={hold.reservationId} className="grid gap-3 rounded-lg bg-slate-50 p-3 md:grid-cols-4 dark:bg-slate-950/40">
            <p className="text-sm font-medium text-slate-800 md:col-span-4 dark:text-slate-100">
              {hold.resourceName || "Resource"} · {hold.quantity} held · {label(hold.status || "ACTIVE")}
            </p>
            <Field label="Delivered">
              <input
                className={inputClass}
                type="number"
                min={0}
                max={hold.quantity}
                value={draft.delivered}
                onChange={(event) => update(hold.reservationId, { delivered: event.target.value })}
                required
              />
            </Field>
            <Field label="If some remains">
              <EnumSelect
                value={draft.remainder}
                values={remainderDisposition}
                onChange={(value) => update(hold.reservationId, { remainder: value })}
              />
            </Field>
            <Field label="Handover reason">
              <EnumSelect value={draft.reason} values={handoverReason} onChange={(value) => update(hold.reservationId, { reason: value })} />
            </Field>
            <p className="self-end text-xs text-slate-500">
              {partial ? `${hold.quantity - delivered} will follow the remainder choice.` : "Full quantity is marked delivered."}
            </p>
          </div>
        );
      })}
      <button className={buttonClass} type="submit" disabled={pending}>{pending ? "Saving…" : "Confirm handover"}</button>
    </form>
  );
}
