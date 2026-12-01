export const PASSWORD_POLICY =
  "Use 12 to 100 characters with at least one letter and one digit.";

export function passwordAccepted(password: string): boolean {
  return (
    password.length >= 12 &&
    password.length <= 100 &&
    /[A-Za-z]/.test(password) &&
    /\d/.test(password)
  );
}
