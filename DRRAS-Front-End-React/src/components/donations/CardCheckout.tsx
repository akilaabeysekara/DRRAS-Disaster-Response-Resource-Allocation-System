import { useState, type FormEvent } from "react";
import { Link } from "react-router-dom";
import { AcceptedCardRow, type AcceptedCard } from "./CardMarks";
import { buttonClass, Field, inputClass } from "../ui/FormBits";
import { api } from "../../lib/api";
import {
  canStartOnlineDonation,
  MIN_LKR_ONLINE_DONATION,
  onlineDonationAmountError,
} from "../../lib/donationAmount";
import { submitPayHereCheckout, type PayHereCheckout } from "../../lib/payhere";
import { useQuery } from "../../lib/useQuery";

type Donor = { name: string; email: string; phone: string };

const needsBillingName = (name: string) => name.trim().split(/\s+/).length < 2;

export default function CardCheckout({ profile }: { profile: Donor }) {
  const acceptedCards = useQuery<AcceptedCard[]>("/api/v1/donation-payments/accepted-cards");
  const askName = needsBillingName(profile.name);
  const [amount, setAmount] = useState("");
  const [currency, setCurrency] = useState("LKR");
  const [firstName, setFirstName] = useState("");
  const [lastName, setLastName] = useState("");
  const [address, setAddress] = useState("");
  const [city, setCity] = useState("");
  const [country, setCountry] = useState("Sri Lanka");
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const amountError = onlineDonationAmountError(amount, currency);
  const checkoutAllowed = canStartOnlineDonation(amount, currency);

  async function startCheckout(event: FormEvent) {
    event.preventDefault();
    const nextAmountError = onlineDonationAmountError(amount, currency);
    if (nextAmountError || !canStartOnlineDonation(amount, currency)) {
      setError(nextAmountError ?? "Enter a valid donation amount.");
      return;
    }
    setError("");
    setSubmitting(true);
    try {
      const checkout = await api<PayHereCheckout>("/api/v1/donation-payments/card", {
        method: "POST",
        body: JSON.stringify({
          amount: Number(amount),
          currency,
          address,
          city,
          country,
          firstName: askName ? firstName : undefined,
          lastName: askName ? lastName : undefined,
        }),
      });
      submitPayHereCheckout(checkout);
    } catch (reason) {
      setSubmitting(false);
      setError(reason instanceof Error ? reason.message : "Request failed");
    }
  }

  return (
    <>
      <div className="rounded-xl border border-slate-200 bg-slate-50 px-4 py-3 text-sm leading-6 text-slate-600 dark:border-slate-800 dark:bg-slate-950/40 dark:text-slate-300">
        <p className="font-medium text-slate-800 dark:text-slate-100">Card details stay on PayHere</p>
        <ul className="mt-2 list-disc space-y-1 pl-5">
          <li>DRRAS sends the amount, currency, and the contact details below.</li>
          <li>The card number, expiry, and security code are entered only on PayHere’s page.</li>
          <li>A receipt is emailed to {profile.email} after PayHere confirms the payment. Starting checkout does not send one.</li>
          <li>The return page reads the payment status from DRRAS. The browser redirect is not proof of payment.</li>
        </ul>
        <p className="mt-2">
          Read the <Link className="font-medium text-sky-700 underline-offset-2 hover:underline dark:text-sky-300" to="/privacy">Privacy Policy</Link>.
        </p>
      </div>
      <AcceptedCardRow cards={acceptedCards.data ?? []} active={null} />
      <p className="text-sm text-slate-600 dark:text-slate-300">
        Donor: {profile.name} · {profile.email} · {profile.phone}
      </p>
      {error && <p className="text-sm text-red-600">{error}</p>}
      <form onSubmit={startCheckout} className="grid gap-3 md:grid-cols-2">
        <Field label="Amount">
          <input
            className={inputClass}
            type="number"
            min={currency === "LKR" ? MIN_LKR_ONLINE_DONATION : 0.01}
            step="0.01"
            value={amount}
            required
            onChange={(event) => {
              setAmount(event.target.value);
              setError("");
            }}
          />
          {currency === "LKR" && (
            <p className="mt-1.5 text-xs leading-5 text-slate-500 dark:text-slate-400">
              Minimum online donation: LKR {MIN_LKR_ONLINE_DONATION.toFixed(2)}.
            </p>
          )}
          {amountError && <p className="mt-1.5 text-sm text-red-600">{amountError}</p>}
        </Field>
        <Field label="Currency">
          <select className={inputClass} value={currency} onChange={(event) => setCurrency(event.target.value)}>
            <option>LKR</option>
            <option>USD</option>
          </select>
        </Field>
        {askName && (
          <>
            <Field label="First name">
              <input className={inputClass} autoComplete="given-name" value={firstName} required onChange={(event) => setFirstName(event.target.value)} />
            </Field>
            <Field label="Last name">
              <input className={inputClass} autoComplete="family-name" value={lastName} required onChange={(event) => setLastName(event.target.value)} />
            </Field>
          </>
        )}
        <Field label="Address">
          <input className={inputClass} autoComplete="street-address" value={address} required maxLength={200} onChange={(event) => setAddress(event.target.value)} />
        </Field>
        <Field label="City">
          <input className={inputClass} autoComplete="address-level2" value={city} required maxLength={50} onChange={(event) => setCity(event.target.value)} />
        </Field>
        <Field label="Country">
          <input className={inputClass} autoComplete="country-name" value={country} required maxLength={50} onChange={(event) => setCountry(event.target.value)} />
        </Field>
        <button className={`${buttonClass} self-end`} type="submit" disabled={submitting || !checkoutAllowed}>
          {submitting ? "Opening PayHere…" : "Pay by card"}
        </button>
      </form>
    </>
  );
}
