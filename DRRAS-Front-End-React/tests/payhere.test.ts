import { describe, expect, it } from "vitest";
import { PAYHERE_FIELD_NAMES, assertPayHereCheckoutUrl, payHereFields } from "../src/lib/payhere";

describe("PayHere checkout form", () => {
  it("posts only PayHere checkout fields", () => {
    const fields = Object.fromEntries(payHereFields({
      merchant_id: "1211149",
      order_id: "DRRAS1",
      amount: "1500.00",
      currency: "LKR",
      hash: "ABC",
      merchant_secret: "hidden",
      card_number: "4242424242424242",
      cvv: "123",
    }));

    expect(fields).toEqual({
      merchant_id: "1211149",
      order_id: "DRRAS1",
      amount: "1500.00",
      currency: "LKR",
      hash: "ABC",
    });
    expect(PAYHERE_FIELD_NAMES).not.toContain("merchant_secret");
    expect(PAYHERE_FIELD_NAMES).not.toContain("card_number");
    expect(PAYHERE_FIELD_NAMES).not.toContain("cvv");
  });

  it("accepts only the PayHere checkout addresses", () => {
    expect(() => assertPayHereCheckoutUrl("https://sandbox.payhere.lk/pay/checkout")).not.toThrow();
    expect(() => assertPayHereCheckoutUrl("https://www.payhere.lk/pay/checkout")).not.toThrow();
    expect(() => assertPayHereCheckoutUrl("https://example.test/pay/checkout")).toThrow(/PayHere/);
    expect(() => assertPayHereCheckoutUrl("http://sandbox.payhere.lk/pay/checkout")).toThrow(/PayHere/);
  });
});
