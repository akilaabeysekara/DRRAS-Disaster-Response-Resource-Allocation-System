export type ChatMarkdownBlock =
  | { type: "heading"; level: 1 | 2 | 3; text: string }
  | { type: "paragraph"; lines: string[] }
  | { type: "ul"; items: string[] }
  | { type: "ol"; items: string[] };

export type ChatMarkdownInline =
  | { type: "text"; value: string }
  | { type: "strong"; value: string }
  | { type: "em"; value: string };

const HEADING = /^(#{1,3})\s+(.+)$/;
const BULLET = /^[-*+]\s+(.+)$/;
const NUMBERED = /^\d+[.)]\s+(.+)$/;

export function parseChatMarkdown(source: string): ChatMarkdownBlock[] {
  const lines = source.replace(/\r\n/g, "\n").split("\n");
  const blocks: ChatMarkdownBlock[] = [];
  let index = 0;

  while (index < lines.length) {
    const line = lines[index] ?? "";
    if (!line.trim()) {
      index += 1;
      continue;
    }

    const heading = line.match(HEADING);
    if (heading) {
      blocks.push({
        type: "heading",
        level: Math.min(heading[1].length, 3) as 1 | 2 | 3,
        text: heading[2].trim(),
      });
      index += 1;
      continue;
    }

    if (BULLET.test(line)) {
      const items: string[] = [];
      while (index < lines.length && BULLET.test(lines[index] ?? "")) {
        items.push((lines[index] ?? "").replace(BULLET, "$1").trim());
        index += 1;
      }
      blocks.push({ type: "ul", items });
      continue;
    }

    if (NUMBERED.test(line)) {
      const items: string[] = [];
      while (index < lines.length && NUMBERED.test(lines[index] ?? "")) {
        items.push((lines[index] ?? "").replace(NUMBERED, "$1").trim());
        index += 1;
      }
      blocks.push({ type: "ol", items });
      continue;
    }

    const paragraph: string[] = [];
    while (index < lines.length) {
      const current = lines[index] ?? "";
      if (!current.trim() || HEADING.test(current) || BULLET.test(current) || NUMBERED.test(current)) {
        break;
      }
      paragraph.push(current);
      index += 1;
    }
    blocks.push({ type: "paragraph", lines: paragraph });
  }

  return blocks;
}

export function parseInlineMarkdown(source: string): ChatMarkdownInline[] {
  const tokens: ChatMarkdownInline[] = [];
  const pattern = /(\*\*[^*]+?\*\*|__[^_]+?__|\*[^*\n]+?\*|_[^_\n]+?_)/g;
  let lastIndex = 0;
  let match: RegExpExecArray | null;

  while ((match = pattern.exec(source)) !== null) {
    if (match.index > lastIndex) {
      pushText(tokens, source.slice(lastIndex, match.index));
    }
    const raw = match[0];
    if ((raw.startsWith("**") && raw.endsWith("**")) || (raw.startsWith("__") && raw.endsWith("__"))) {
      tokens.push({ type: "strong", value: stripMarkdownMarkers(raw.slice(2, -2)) });
    } else {
      tokens.push({ type: "em", value: stripMarkdownMarkers(raw.slice(1, -1)) });
    }
    lastIndex = match.index + raw.length;
  }

  if (lastIndex < source.length) {
    pushText(tokens, source.slice(lastIndex));
  }
  return tokens;
}

export function stripMarkdownMarkers(value: string): string {
  return value
    .replace(/\*\*/g, "")
    .replace(/__/g, "")
    .replace(/(^|[^\w*])\*([^*\n]+)\*(?!\w)/g, "$1$2")
    .replace(/(^|[^\w_])_([^_\n]+)_(?!\w)/g, "$1$2");
}

function pushText(tokens: ChatMarkdownInline[], value: string): void {
  const cleaned = stripMarkdownMarkers(value);
  if (cleaned) {
    tokens.push({ type: "text", value: cleaned });
  }
}
