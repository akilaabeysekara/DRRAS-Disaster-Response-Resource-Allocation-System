export type PayHereCheckout = {
  checkoutUrl: string;
  orderId: string;
  donationId: string;
  paymentId: string;
  donationStatus: string;
  paymentStatus: string;
  fields: Record<string, string>;
};

export const PAYHERE_CHECKOUT_URLS = new Set([
  "https://sandbox.payhere.lk/pay/checkout",
  "https://www.payhere.lk/pay/checkout",
]);

export const PAYHERE_FIELD_NAMES = [
  "merchant_id",
  "return_url",
  "cancel_url",
  "notify_url",
  "first_name",
  "last_name",
  "email",
  "phone",
  "address",
  "city",
  "country",
  "order_id",
  "items",
  "currency",
  "amount",
  "custom_1",
  "custom_2",
  "hash",
] as const;

export function payHereFields(fields: Record<string, string>): Array<[string, string]> {
  return PAYHERE_FIELD_NAMES.flatMap((name) => {
    const value = fields[name];
    if (value == null || value === "") {
      return [];
    }
    return [[name, value]];
  });
}

export function assertPayHereCheckoutUrl(url: string): void {
  if (!PAYHERE_CHECKOUT_URLS.has(url)) {
    throw new Error("Checkout URL is not a PayHere address");
  }
}

export function submitPayHereCheckout(checkout: PayHereCheckout): void {
  assertPayHereCheckoutUrl(checkout.checkoutUrl);
  const form = document.createElement("form");
  form.method = "POST";
  form.action = checkout.checkoutUrl;
  form.acceptCharset = "UTF-8";
  for (const [name, value] of payHereFields(checkout.fields)) {
    const input = document.createElement("input");
    input.type = "hidden";
    input.name = name;
    input.value = value;
    form.appendChild(input);
  }
  document.body.appendChild(form);
  form.submit();
}
