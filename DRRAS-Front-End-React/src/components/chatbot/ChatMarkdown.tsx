import { parseChatMarkdown, parseInlineMarkdown, type ChatMarkdownInline } from "./chatMarkdown";

function Inline({ text }: { text: string }) {
  return (
    <>
      {parseInlineMarkdown(text).map((token, index) => (
        <InlineToken key={`${token.type}-${index}`} token={token} />
      ))}
    </>
  );
}

function InlineToken({ token }: { token: ChatMarkdownInline }) {
  if (token.type === "strong") {
    return <strong className="font-semibold text-inherit">{token.value}</strong>;
  }
  if (token.type === "em") {
    return <em className="italic">{token.value}</em>;
  }
  return token.value;
}

export function ChatMarkdown({ text }: { text: string }) {
  const blocks = parseChatMarkdown(text);
  if (blocks.length === 0) {
    return <p className="whitespace-pre-wrap break-words">{text}</p>;
  }

  return (
    <div className="space-y-2 break-words">
      {blocks.map((block, index) => {
        if (block.type === "heading") {
          const Heading = block.level === 1 ? "h3" : block.level === 2 ? "h4" : "h5";
          return (
            <Heading key={`heading-${index}`} className="font-semibold text-inherit">
              <Inline text={block.text} />
            </Heading>
          );
        }
        if (block.type === "ul") {
          return (
            <ul key={`ul-${index}`} className="list-disc space-y-1 pl-4">
              {block.items.map((item, itemIndex) => (
                <li key={`ul-${index}-${itemIndex}`}>
                  <Inline text={item} />
                </li>
              ))}
            </ul>
          );
        }
        if (block.type === "ol") {
          return (
            <ol key={`ol-${index}`} className="list-decimal space-y-1 pl-4">
              {block.items.map((item, itemIndex) => (
                <li key={`ol-${index}-${itemIndex}`}>
                  <Inline text={item} />
                </li>
              ))}
            </ol>
          );
        }
        return (
          <p key={`p-${index}`} className="whitespace-pre-wrap">
            {block.lines.map((line, lineIndex) => (
              <span key={`p-${index}-${lineIndex}`}>
                {lineIndex > 0 && <br />}
                <Inline text={line} />
              </span>
            ))}
          </p>
        );
      })}
    </div>
  );
}
