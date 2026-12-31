
import {
  useState,
  useEffect,
  useRef,
  type KeyboardEvent,
} from "react";

import {
  Bot,
  MessageCircle,
  X,
  Send,
} from "lucide-react";

import { askAssistant, askNarratedAssistant, withRecordedModeAdvice } from "../../lib/api";
import { ChatMarkdown } from "./ChatMarkdown";

interface Message {
  id: number;
  sender: "user" | "bot";
  text: string;
  mode?: "recorded" | "narrated";
  operational?: string;
  pending?: boolean;
  error?: boolean;
}

export const MODE_COPY = {
  recorded: {
    label: "Recorded",
    description: "Verified information from DRRAS records.",
    pending: "Looking up DRRAS records…",
  },
  narrated: {
    label: "Narrated",
    description: "AI-generated explanations and recommendations based on DRRAS information.",
    pending: "Preparing an explanation from DRRAS records…",
  },
} as const;

const ChatBot = () => {
  const [isOpen, setIsOpen] = useState(false);

  const [input, setInput] = useState("");
  const [mode, setMode] = useState<"recorded" | "narrated">("narrated");

  const [sending, setSending] = useState(false);
  const [messages, setMessages] = useState<Message[]>([
    {
      id: 1,
      sender: "bot",
      text: "Ask about public DRRAS disaster information: recorded risks, events, districts, and shelters. I cannot register victims, allocate resources, change inventory, approve aid, or start a rescue.",
    },
  ]);
  const nextId = useRef(2);

  // =========================
  // AUTO-SCROLL REFERENCE
  // =========================

  const messagesEndRef = useRef<HTMLDivElement | null>(null);

  // =========================
  // AUTO-SCROLL TO LATEST MESSAGE
  // =========================

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({
      behavior: "smooth",
      block: "end",
    });
  }, [messages]);

  // =========================
  // SEND MESSAGE
  // =========================

  const sendMessage = () => {
    const trimmedInput = input.trim();
    if (!trimmedInput || sending) return;

    const userMessage: Message = {
      id: nextId.current++,
      sender: "user",
      text: trimmedInput,
    };
    const pendingId = nextId.current++;
    setMessages((previousMessages) => [
      ...previousMessages,
      userMessage,
      { id: pendingId, sender: "bot", text: MODE_COPY[mode].pending, mode, pending: true },
    ]);
    setInput("");
    setSending(true);

    const ask = mode === "narrated" ? askNarratedAssistant : askAssistant;
    ask(trimmedInput)
      .then((answer) => {
        setMessages((previousMessages) => previousMessages.map((message) => (
          message.id === pendingId
            ? { ...message, text: answer.text, operational: answer.operational, pending: false }
            : message
        )));
      })
      .catch((reason: unknown) => {
        const failure = reason instanceof Error
          ? reason.message
          : "The decision-support service did not answer. Nothing was changed.";
        setMessages((previousMessages) => previousMessages.map((message) => (
          message.id === pendingId
            ? {
                ...message,
                pending: false,
                error: true,
                text: mode === "narrated" ? withRecordedModeAdvice(failure) : failure,
              }
            : message
        )));
      })
      .finally(() => setSending(false));
  };

  // =========================
  // ENTER KEY HANDLER
  // =========================

  const handleKeyDown = (
    event: KeyboardEvent<HTMLInputElement>
  ) => {
    if (event.key === "Enter") {
      event.preventDefault();
      sendMessage();
    }
  };

  return (
    <>
      {/* ========================= */}
      {/* FLOATING CHAT BUTTON */}
      {/* ========================= */}

      {!isOpen && (
        <div className="fixed bottom-5 right-5 z-[1100]">
          <div className="drras-chat-bob relative h-14 w-14">
            <span
              className="drras-chat-pulse pointer-events-none absolute inset-0 rounded-full bg-drras-navy shadow-[0_0_22px_8px_rgb(12_39_68/0.7)]"
              aria-hidden="true"
            />
            <span
              className="drras-chat-pulse drras-chat-pulse-late pointer-events-none absolute inset-0 rounded-full bg-sky-800 shadow-[0_0_28px_10px_rgb(3_105_161/0.55)]"
              aria-hidden="true"
            />
            <button
              onClick={() => setIsOpen(true)}
              className="
                group
                relative
                z-10
                flex
                h-14
                w-14
                items-center
                justify-center

                rounded-full
                bg-drras-navy
                text-white

                shadow-[0_0_22px_6px_rgb(12_39_68/0.75)]

                transition-[background-color,box-shadow]
                duration-200
                ease-out

                hover:bg-drras-navy-hover
                hover:shadow-[0_0_28px_8px_rgb(18_52_86/0.9)]

                focus-visible:outline
                focus-visible:outline-2
                focus-visible:outline-offset-2
                focus-visible:outline-sky-300
              "
              aria-label="Open DRRAS Assistant"
            >
              <MessageCircle size={26} strokeWidth={2.5} />
            </button>
          </div>
        </div>
      )}

      {/* ========================= */}
      {/* CHAT WINDOW */}
      {/* ========================= */}

      {isOpen && (
        <button
          type="button"
          className="fixed inset-0 z-[1090] cursor-default bg-transparent"
          aria-label="Close chatbot"
          onClick={() => setIsOpen(false)}
        />
      )}

      {isOpen && (
        <div
          className="
            fixed
            bottom-3
            right-3
            z-[1100]

            flex
            h-[min(760px,calc(100dvh-1.5rem))]
            w-[min(440px,calc(100vw-1.5rem))]

            max-sm:top-16
            max-sm:left-3
            max-sm:h-auto
            max-sm:w-auto

            flex-col
            overflow-hidden

            rounded-2xl
            border
            border-sky-900

            bg-slate-950
            text-white

            shadow-2xl
            shadow-slate-950/40

            motion-safe:animate-in
            motion-safe:fade-in
            motion-safe:zoom-in-95
            motion-safe:duration-200
          "
        >
          {/* ========================= */}
          {/* HEADER */}
          {/* ========================= */}

          <div
            className="
              flex
              items-center
              justify-between

              border-b
              border-sky-900

              bg-[#07182e]
              px-4
              py-3
            "
          >
            <div className="flex items-center gap-3">
              {/* Bot Icon */}

              <div
                className="
                  flex
                  h-10
                  w-10
                  items-center
                  justify-center

                  rounded-full
                  bg-sky-600
                  text-white

                  shadow-md
                  shadow-sky-500/20
                "
              >
                <Bot
                  size={22}
                  strokeWidth={2}
                />
              </div>

              {/* Bot Information */}

              <div>
                <h3 className="text-sm font-semibold text-white">
                  DRRAS Assistant
                </h3>

                <div className="mt-1 flex items-center gap-1.5">
                  <span
                    className="
                      h-2
                      w-2
                      rounded-full
                      bg-sky-400
                    "
                  />

                  <p className="text-xs text-sky-300">
                    Disaster Response Support
                  </p>
                </div>
              </div>
            </div>

            {/* Close Button */}

            <button
              onClick={() => setIsOpen(false)}
              className="
                rounded-lg
                p-2

                text-sky-200
                transition-all
                duration-200

                hover:bg-sky-800
                hover:text-white
                hover:rotate-90

                active:scale-95

                focus:outline-none
                focus:ring-2
                focus:ring-sky-400

                motion-reduce:transition-none
                motion-reduce:hover:rotate-0
              "
              aria-label="Close chatbot"
            >
              <X
                size={20}
                strokeWidth={2}
              />
            </button>
          </div>

          {/* ========================= */}
          {/* SUBTITLE */}
          {/* ========================= */}

          <div
            className="
              flex
              items-center
              justify-center
              gap-2

              border-b
              border-sky-900

              bg-slate-900
              px-4
              py-2

              text-xs
              font-medium
              text-sky-400
            "
          >
            <MessageCircle
              size={14}
              strokeWidth={2}
            />

            <span>
              Disaster Response Assistant
            </span>
          </div>

          {/* ========================= */}
          {/* MESSAGES */}
          {/* ========================= */}

          <div
            className="
              min-h-0
              flex-1
              space-y-4
              overflow-y-auto
              bg-slate-950
              p-4
            "
            aria-live="polite"
          >
            {messages.map((message) => (
              <div
                key={message.id}
                className={`flex ${
                  message.sender === "user"
                    ? "justify-end"
                    : "justify-start"
                }`}
              >
                <div
                  className={`max-w-[85%] rounded-2xl px-4 py-3 text-sm leading-relaxed shadow-sm ${
                    message.sender === "user"
                      ? `
                        rounded-br-sm
                        bg-sky-700
                        text-white
                        shadow-slate-950/20
                      `
                      : `
                        rounded-bl-sm
                        border
                        border-slate-700
                        bg-slate-800
                        text-slate-200
                      `
                  } ${message.error ? "border-red-800 text-red-100" : ""} ${message.pending ? "text-slate-400" : ""}`}
                >
                  {message.sender === "bot" && message.mode && !message.pending && (
                    <p className="mb-1 text-[10px] font-semibold uppercase tracking-wide text-sky-300">
                      {MODE_COPY[message.mode].label}
                    </p>
                  )}
                  {message.sender === "bot" ? (
                    <ChatMarkdown text={message.text} />
                  ) : (
                    <p className="whitespace-pre-wrap break-words">{message.text}</p>
                  )}
                  {message.operational && (
                    <div className="mt-3 border-t border-slate-600 pt-3">
                      <p className="mb-1 text-[10px] font-semibold uppercase tracking-wide text-amber-200">
                        Operational decision support
                      </p>
                      <ChatMarkdown text={message.operational} />
                    </div>
                  )}
                </div>
              </div>
            ))}

            {/* ========================= */}
            {/* AUTO-SCROLL TARGET */}
            {/* ========================= */}

            <div ref={messagesEndRef} />
          </div>

          {/* ========================= */}
          {/* INPUT AREA */}
          {/* ========================= */}

          <div
            className="
              border-t
              border-sky-900

              bg-slate-900
              p-3
            "
          >
            <div className="mb-2 flex gap-1.5" role="group" aria-label="Response mode">
              {(["narrated", "recorded"] as const).map((option) => (
                <button
                  key={option}
                  type="button"
                  aria-pressed={mode === option}
                  title={MODE_COPY[option].description}
                  className={`rounded-full border px-3 py-1 text-xs font-semibold ${
                    mode === option
                      ? "border-sky-400 bg-sky-950 text-sky-100"
                      : "border-slate-700 text-slate-400"
                  }`}
                  onClick={() => setMode(option)}
                >
                  {MODE_COPY[option].label}
                </button>
              ))}
            </div>
            <div className="flex items-center gap-2">
              {/* Text Input */}

              <input
                type="text"
                value={input}
                onChange={(event) => setInput(event.target.value)}
                onKeyDown={handleKeyDown}
                placeholder="Ask about a district, risk level, shelter, or safety precaution"
                aria-label="Chat message"
                className="
                  min-w-0
                  flex-1

                  rounded-full
                  border
                  border-slate-700

                  bg-slate-800
                  px-4
                  py-3

                  text-sm
                  text-white

                  outline-none

                  placeholder:text-slate-500

                  transition-all
                  duration-200

                  focus:border-sky-500
                  focus:ring-1
                  focus:ring-sky-500
                "
              />

              {/* Send Button */}

              <button
                onClick={sendMessage}
                disabled={!input.trim() || sending}
                className="
                  flex
                  h-11
                  w-11
                  shrink-0
                  items-center
                  justify-center

                  rounded-full
                  bg-sky-600
                  text-white

                  shadow-md
                  shadow-sky-500/20

                  transition-all
                  duration-200

                  hover:scale-105
                  hover:bg-sky-500
                  hover:shadow-lg
                  hover:shadow-sky-500/30

                  active:scale-95

                  disabled:cursor-not-allowed
                  disabled:opacity-40
                  disabled:hover:scale-100
                  disabled:hover:shadow-md

                  focus:outline-none
                  focus:ring-2
                  focus:ring-sky-400

                  motion-reduce:transition-none
                  motion-reduce:hover:scale-100
                "
                aria-label="Send message"
              >
                <Send
                  size={18}
                  strokeWidth={2}
                />
              </button>
            </div>

            {/* Footer Text */}

            <p className="mt-2 text-center text-[10px] leading-4 text-slate-500">
              {MODE_COPY[mode].description}
            </p>
            <p className="mt-1 text-center text-[10px] leading-4 text-slate-500">
              Advisory only. Recommendations do not change DRRAS records.
            </p>
          </div>
        </div>
      )}
    </>
  );
};

export default ChatBot;