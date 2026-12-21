export const MIN_LKR_ONLINE_DONATION = 50;
export const MIN_LKR_ONLINE_DONATION_MESSAGE = "Minimum online donation amount is LKR 50.00.";

export function parseDonationAmount(value: string): number | null {
  const trimmed = value.trim();
  if (!trimmed) {
    return null;
  }
  const amount = Number(trimmed);
  if (!Number.isFinite(amount)) {
    return null;
  }
  return amount;
}

export function onlineDonationAmountError(amountValue: string, currency: string): string | null {
  const amount = parseDonationAmount(amountValue);
  if (amount == null) {
    return amountValue.trim() ? "Enter a valid donation amount." : null;
  }
  if (currency === "LKR" && amount < MIN_LKR_ONLINE_DONATION) {
    return MIN_LKR_ONLINE_DONATION_MESSAGE;
  }
  if (amount <= 0) {
    return "Enter a valid donation amount.";
  }
  return null;
}

export function canStartOnlineDonation(amountValue: string, currency: string): boolean {
  const amount = parseDonationAmount(amountValue);
  if (amount == null || amount <= 0) {
    return false;
  }
  return onlineDonationAmountError(amountValue, currency) == null;
}
