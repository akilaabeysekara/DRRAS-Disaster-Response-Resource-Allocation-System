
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

import { askAssistant } from "../../lib/api";

interface Message {
  id: number;
  sender: "user" | "bot";
  text: string;
}

const ChatBot = () => {
  const [isOpen, setIsOpen] = useState(false);

  const [input, setInput] = useState("");

  const [sending, setSending] = useState(false);
  const [messages, setMessages] = useState<Message[]>([
    {
      id: 1,
      sender: "bot",
      text: "I answer from recorded DRRAS decision-support data. I cannot register victims, allocate resources, change inventory, approve aid, or start a rescue.",
    },
  ]);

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
      id: Date.now(),
      sender: "user",
      text: trimmedInput,
    };
    setMessages((previousMessages) => [...previousMessages, userMessage]);
    setInput("");
    setSending(true);

    askAssistant(trimmedInput)
      .then((answer) => {
        setMessages((previousMessages) => [
          ...previousMessages,
          { id: Date.now() + 1, sender: "bot", text: answer },
        ]);
      })
      .catch((reason: unknown) => {
        setMessages((previousMessages) => [
          ...previousMessages,
          {
            id: Date.now() + 1,
            sender: "bot",
            text: reason instanceof Error
              ? reason.message
              : "The decision-support service did not answer. Nothing was changed.",
          },
        ]);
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
        <button
          onClick={() => setIsOpen(true)}
          className="
            group
            fixed
            bottom-6
            right-6
            z-[9999]

            flex
            h-16
            w-16
            items-center
            justify-center

            rounded-full
            bg-green-500
            text-white

            shadow-lg
            shadow-green-500/30

            transition-all
            duration-300
            ease-in-out

            hover:scale-110
            hover:bg-green-600
            hover:shadow-xl
            hover:shadow-green-500/50

            active:scale-95

            motion-reduce:transition-none
            motion-reduce:hover:scale-100

            focus:outline-none
            focus:ring-2
            focus:ring-green-400
            focus:ring-offset-2
            focus:ring-offset-slate-950
          "
          aria-label="Open DRRAS Assistant"
        >
          <MessageCircle
            size={30}
            strokeWidth={2.5}
            className="
              transition-transform
              duration-300
              group-hover:rotate-12

              motion-reduce:transition-none
              motion-reduce:group-hover:rotate-0
            "
          />

          {/* Online Indicator */}

          <span
            className="
              absolute
              right-0
              top-0

              h-4
              w-4

              rounded-full
              border-2
              border-slate-950
              bg-emerald-300

              motion-safe:animate-pulse
            "
            aria-hidden="true"
          />
        </button>
      )}

      {/* ========================= */}
      {/* CHAT WINDOW */}
      {/* ========================= */}

      {isOpen && (
        <div
          className="
            fixed
            bottom-6
            right-6
            z-[9999]

            flex
            h-[520px]
            w-[380px]
            max-w-[calc(100vw-2rem)]

            flex-col
            overflow-hidden

            rounded-2xl
            border
            border-green-800

            bg-slate-950
            text-white

            shadow-2xl
            shadow-green-950/40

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
              border-green-900

              bg-green-950/70
              px-4
              py-4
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
                  bg-green-500
                  text-white

                  shadow-md
                  shadow-green-500/20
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
                      bg-emerald-400
                    "
                  />

                  <p className="text-xs text-green-300">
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

                text-green-200
                transition-all
                duration-200

                hover:bg-green-800
                hover:text-white
                hover:rotate-90

                active:scale-95

                focus:outline-none
                focus:ring-2
                focus:ring-green-400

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
              border-green-900

              bg-slate-900
              px-4
              py-3

              text-xs
              font-medium
              text-green-400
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
                        bg-green-600
                        text-white
                        shadow-green-950/20
                      `
                      : `
                        rounded-bl-sm
                        border
                        border-slate-700
                        bg-slate-800
                        text-slate-200
                      `
                  }`}
                >
                  {message.text}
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
              border-green-900

              bg-slate-900
              p-3
            "
          >
            <div className="flex items-center gap-2">
              {/* Text Input */}

              <input
                type="text"
                value={input}
                onChange={(event) => setInput(event.target.value)}
                onKeyDown={handleKeyDown}
                placeholder="Ask about recorded risks, shelters, or shortages"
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

                  focus:border-green-500
                  focus:ring-1
                  focus:ring-green-500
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
                  bg-green-500
                  text-white

                  shadow-md
                  shadow-green-500/20

                  transition-all
                  duration-200

                  hover:scale-105
                  hover:bg-green-600
                  hover:shadow-lg
                  hover:shadow-green-500/30

                  active:scale-95

                  disabled:cursor-not-allowed
                  disabled:opacity-40
                  disabled:hover:scale-100
                  disabled:hover:shadow-md

                  focus:outline-none
                  focus:ring-2
                  focus:ring-green-400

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

            <p className="mt-2 text-center text-[10px] text-slate-500">
              Advisory only. Recommendations do not change DRRAS records.
            </p>
          </div>
        </div>
      )}
    </>
  );
};

export default ChatBot;