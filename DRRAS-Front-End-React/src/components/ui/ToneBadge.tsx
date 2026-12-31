import { toneClass } from "../../lib/tones";

export function ToneBadge({
  value,
  column,
}: {
  value: string;
  column?: string;
}) {
  const text = value || "-";
  if (text === "-") {
    return <span>-</span>;
  }
  const classes = toneClass(text, column);
  if (!classes) {
    return <span className="whitespace-nowrap">{text}</span>;
  }
  return <span className={classes}>{text}</span>;
}
