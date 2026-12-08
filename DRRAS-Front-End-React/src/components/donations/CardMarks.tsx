export type AcceptedCard = { code: string; name: string };

/** Mirrors CardBrand.identify so the badge can highlight while the donor types. The server still decides. */
export function detectCardBrand(cardNumber: string): string | null {
  const digits = cardNumber.replace(/[ -]/g, "");
  if (digits.length < 4 || /\D/.test(digits)) {
    return null;
  }
  if (digits.startsWith("34") || digits.startsWith("37")) {
    return "AMEX";
  }
  const prefix4 = Number(digits.slice(0, 4));
  if (prefix4 >= 3528 && prefix4 <= 3589) {
    return "JCB";
  }
  if (prefix4 >= 2221 && prefix4 <= 2720) {
    return "MASTERCARD";
  }
  const prefix2 = Number(digits.slice(0, 2));
  if (prefix2 >= 51 && prefix2 <= 55) {
    return "MASTERCARD";
  }
  if (digits.startsWith("62")) {
    return "UNIONPAY";
  }
  if (digits.startsWith("4")) {
    return "VISA";
  }
  return null;
}

export function AcceptedCardRow({ cards, active }: { cards: AcceptedCard[]; active: string | null }) {
  if (cards.length === 0) {
    return null;
  }
  return (
    <ul className="flex flex-wrap gap-2" aria-label="Accepted cards">
      {cards.map((card) => (
        <li key={card.code}>
          <CardMark code={card.code} name={card.name} active={active === card.code} />
        </li>
      ))}
    </ul>
  );
}

function CardMark({ code, name, active }: { code: string; name: string; active: boolean }) {
  const ring = active ? "ring-2 ring-sky-600 ring-offset-2 dark:ring-offset-slate-900" : "ring-1 ring-slate-200 dark:ring-slate-700";
  return (
    <span className={`inline-flex h-8 items-center rounded-md px-1 ${ring}`} title={name}>
      <Mark code={code} />
      <span className="sr-only">{name}</span>
    </span>
  );
}

function Mark({ code }: { code: string }) {
  if (code === "VISA") {
    return <span className="rounded bg-[#1a1f71] px-2 py-0.5 text-[13px] font-bold italic tracking-wide text-white">VISA</span>;
  }
  if (code === "MASTERCARD") {
    return (
      <span className="relative inline-block h-5 w-8" aria-hidden="true">
        <span className="absolute left-0 top-0 h-5 w-5 rounded-full bg-[#eb001b]" />
        <span className="absolute left-3 top-0 h-5 w-5 rounded-full bg-[#f79e1b] opacity-90" />
      </span>
    );
  }
  if (code === "AMEX") {
    return <span className="rounded bg-[#2e77bc] px-1.5 py-0.5 text-[11px] font-bold tracking-wide text-white">AMEX</span>;
  }
  if (code === "UNIONPAY") {
    return (
      <span className="inline-flex overflow-hidden rounded text-[10px] font-bold leading-none">
        <span className="bg-[#e21836] px-1 py-1 text-white">Union</span>
        <span className="bg-[#00447c] px-1 py-1 text-white">Pay</span>
      </span>
    );
  }
  return (
    <span className="inline-flex overflow-hidden rounded text-[11px] font-bold text-white">
      <span className="bg-[#0e4c96] px-1 py-0.5">J</span>
      <span className="bg-[#e10600] px-1 py-0.5">C</span>
      <span className="bg-[#00915a] px-1 py-0.5">B</span>
    </span>
  );
}
