import { describe, expect, it } from "vitest";
import {
  canStartOnlineDonation,
  MIN_LKR_ONLINE_DONATION_MESSAGE,
  onlineDonationAmountError,
} from "../src/lib/donationAmount";
import { PAYHERE_FIELD_NAMES, assertPayHereCheckoutUrl, payHereFields } from "../src/lib/payhere";
import { safeInternalPath } from "../src/lib/returnPath";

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

  it("returns the donor to the payment page after sign-in and rejects an open redirect", () => {
    expect(safeInternalPath("/donations/payment/return?order_id=DRRAS1")).toBe(
      "/donations/payment/return?order_id=DRRAS1",
    );
    expect(safeInternalPath("https://evil.example/phish")).toBeNull();
    expect(safeInternalPath("//evil.example")).toBeNull();
  });

  it("rejects LKR amounts below 50 and allows 50 and 100", () => {
    for (const amount of ["10", "20", "49", "49.99"]) {
      expect(onlineDonationAmountError(amount, "LKR")).toBe(MIN_LKR_ONLINE_DONATION_MESSAGE);
      expect(canStartOnlineDonation(amount, "LKR")).toBe(false);
    }
    expect(onlineDonationAmountError("50", "LKR")).toBeNull();
    expect(canStartOnlineDonation("50", "LKR")).toBe(true);
    expect(onlineDonationAmountError("100", "LKR")).toBeNull();
    expect(canStartOnlineDonation("100", "LKR")).toBe(true);
  });

  it("does not apply the LKR 50 minimum to USD donations", () => {
    expect(onlineDonationAmountError("10", "USD")).toBeNull();
    expect(canStartOnlineDonation("10", "USD")).toBe(true);
  });
});
