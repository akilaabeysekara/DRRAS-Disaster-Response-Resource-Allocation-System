import { describe, expect, it } from "vitest";
import { parseChatMarkdown, parseInlineMarkdown, stripMarkdownMarkers } from "../src/components/chatbot/chatMarkdown";

describe("chat markdown", () => {
  it("turns bold markers into strong tokens", () => {
    expect(parseInlineMarkdown("The area is **medium risk** near **Galle Kaluwella low-land zone**.")).toEqual([
      { type: "text", value: "The area is " },
      { type: "strong", value: "medium risk" },
      { type: "text", value: " near " },
      { type: "strong", value: "Galle Kaluwella low-land zone" },
      { type: "text", value: "." },
    ]);
  });

  it("renders italic, lists, paragraphs, and headings", () => {
    const blocks = parseChatMarkdown(`## Situation

The recorded level is *elevated*.

- Move to higher ground
- Follow official warnings

1. Check alerts
2. Use an open shelter`);

    expect(blocks).toEqual([
      { type: "heading", level: 2, text: "Situation" },
      { type: "paragraph", lines: ["The recorded level is *elevated*."] },
      { type: "ul", items: ["Move to higher ground", "Follow official warnings"] },
      { type: "ol", items: ["Check alerts", "Use an open shelter"] },
    ]);
    expect(parseInlineMarkdown("The recorded level is *elevated*.")).toEqual([
      { type: "text", value: "The recorded level is " },
      { type: "em", value: "elevated" },
      { type: "text", value: "." },
    ]);
  });

  it("strips leftover markdown markers from plain text", () => {
    expect(stripMarkdownMarkers("plain ** leftover")).toBe("plain  leftover");
    expect(parseInlineMarkdown("unmatched ** markers")).toEqual([
      { type: "text", value: "unmatched  markers" },
    ]);
  });
});
