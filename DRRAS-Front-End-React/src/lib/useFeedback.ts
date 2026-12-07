import { useState } from "react";

export function useFeedback() {
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [pending, setPending] = useState(false);

  async function run(action: () => Promise<string | void>) {
    setError("");
    setMessage("");
    setPending(true);
    try {
      const result = await action();
      if (result) {
        setMessage(result);
      }
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : "Request failed");
    } finally {
      setPending(false);
    }
  }

  return { message, error, pending, run };
}
