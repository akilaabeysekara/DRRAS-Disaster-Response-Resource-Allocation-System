import { useEffect, useState } from "react";
import { Link, useLocation, useSearchParams } from "react-router-dom";
import { buttonClass, Panel, quietButtonClass } from "../components/ui/FormBits";
import { PageLayout } from "../layouts/PageLayout";
import { useAuth } from "../context/AuthContext";
import { api } from "../lib/api";

type CardPayment = {
  orderId: string;
  amount: number;
  currency: string;
  paymentStatus: string;
  donationStatus: string;
  cardBrand?: string;
  cardLast4?: string;
};

const labels: Record<string, string> = {
  PENDING: "Payment pending",
  SUCCESS: "Payment successful",
  FAILED: "Payment failed",
  CANCELLED: "Payment cancelled",
  CHARGEDBACK: "Payment charged back",
  RECORDED: "Payment recorded",
};

export default function DonationPaymentResult() {
  const { session } = useAuth();
  const location = useLocation();
  const [params] = useSearchParams();
  const orderId = params.get("order_id") ?? "";
  const [payment, setPayment] = useState<CardPayment | null>(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(Boolean(orderId));
  const cameFromCancel = location.pathname.endsWith("/cancel");

  useEffect(() => {
    if (!session || !orderId) {
      setLoading(false);
      return;
    }
    let active = true;
    let timer = 0;
    let attempts = 0;

    async function load() {
      try {
        const status = await api<CardPayment>(`/api/v1/donation-payments/card/${encodeURIComponent(orderId)}`);
        if (!active) {
          return;
        }
        setPayment(status);
        setError("");
        if (status.paymentStatus === "PENDING" && attempts < 5) {
          attempts += 1;
          timer = window.setTimeout(() => {
            void load();
          }, 2000);
          return;
        }
        setLoading(false);
      } catch (reason) {
        if (!active) {
          return;
        }
        setPayment(null);
        setError(reason instanceof Error ? reason.message : "Request failed");
        setLoading(false);
      }
    }

    setLoading(true);
    void load();
    return () => {
      active = false;
      window.clearTimeout(timer);
    };
  }, [orderId, session]);

  const title = !orderId
    ? "Payment status unavailable"
    : loading && !payment
      ? "Payment processing"
      : payment
        ? labels[payment.paymentStatus] ?? "Payment status"
        : "Payment status unavailable";

  return (
    <PageLayout className="gap-6">
      <Panel title={title}>
        <p className="text-sm leading-6 text-slate-600 dark:text-slate-300">
          This page shows the payment status stored by DRRAS.
          {cameFromCancel ? " Returning from PayHere is not treated as a cancelled or successful payment." : " The redirect from PayHere is not treated as proof of payment."}
        </p>
        {!session && (
          <div className="flex flex-wrap gap-2">
            <Link
              className={buttonClass}
              to="/login"
              state={{
                from: `${location.pathname}${location.search}`,
                reason: "Sign in with the same donor account to load the payment.",
              }}
            >
              Sign in
            </Link>
            <p className="text-sm text-slate-600 dark:text-slate-300">Sign in with the same donor account to load the payment.</p>
          </div>
        )}
        {session && !orderId && (
          <p className="text-sm text-slate-600 dark:text-slate-300">The return from PayHere did not include an order reference.</p>
        )}
        {error && <p className="text-sm text-red-600">{error}</p>}
        {loading && payment?.paymentStatus === "PENDING" && (
          <p className="text-sm text-slate-600 dark:text-slate-300">Payment pending. Checking DRRAS again…</p>
        )}
        {payment && (
          <p className="text-sm text-slate-700 dark:text-slate-200">
            {payment.amount} {payment.currency}
            {payment.cardBrand ? ` · ${payment.cardBrand}` : ""}
            {payment.cardLast4 ? ` ending ${payment.cardLast4}` : ""}
            {` · ${payment.orderId}`}
            {` · donation ${payment.donationStatus}`}
          </p>
        )}
        {payment?.paymentStatus === "SUCCESS" && payment.donationStatus === "VERIFIED" && (
          <p className="text-sm leading-6 text-slate-600 dark:text-slate-300">
            Your donation was successfully verified. A payment receipt will be sent to your registered email address.
          </p>
        )}
        <Link className={quietButtonClass} to="/donations">Back to donations</Link>
      </Panel>
    </PageLayout>
  );
}
