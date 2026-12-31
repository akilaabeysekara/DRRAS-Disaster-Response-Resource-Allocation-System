export function confirmDelete(subject: string): boolean {
  return window.confirm(`Are you sure you want to delete this ${subject}? This cannot be undone.`);
}
