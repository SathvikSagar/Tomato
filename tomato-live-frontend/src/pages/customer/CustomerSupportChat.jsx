
import { useState } from "react";
import {
  Bot,
  MessageCircle,
  X,
  Send,
  LoaderCircle,
  User
} from "lucide-react";
import api from "../../services/api";
import "./CustomerSupportChat.css";

export default function CustomerSupportChat() {
  const [isOpen, setIsOpen] = useState(false);
  const [orderId, setOrderId] = useState("");
  const [question, setQuestion] = useState("");
  const [messages, setMessages] = useState([
    {
      role: "assistant",
      text: "Hi! I'm Tomato AI Support. 🍅 How can I help you today? Enter your order ID and ask me anything about your order."
    }
  ]);
  const [sending, setSending] = useState(false);

  const sendMessage = async (e) => {
    e.preventDefault();

    if (!orderId.trim() || !question.trim() || sending) return;

    const userQuestion = question.trim();
    const selectedOrderId = Number(orderId);

    if (!Number.isInteger(selectedOrderId) || selectedOrderId <= 0) {
      setMessages((prev) => [
        ...prev,
        { role: "assistant", text: "Please enter a valid order ID." }
      ]);
      return;
    }

    setMessages((prev) => [
      ...prev,
      { role: "user", text: userQuestion }
    ]);

    setQuestion("");
    setSending(true);

    try {
      const response = await api.post("/support/ask", {
        orderId: selectedOrderId,
        question: userQuestion
      });

      setMessages((prev) => [
        ...prev,
        {
          role: "assistant",
          text: response.data.answer,
          orderStatus: response.data.orderStatus,
          delayReason: response.data.delayReason
        }
      ]);
    } catch (err) {
      const message =
        err.response?.status === 404
          ? "I couldn't find that order under your account. Please check the order ID."
          : err.response?.data?.message ||
            "Sorry, support is temporarily unavailable. Please try again.";

      setMessages((prev) => [
        ...prev,
        { role: "assistant", text: message }
      ]);
    } finally {
      setSending(false);
    }
  };

  return (
    <div className="tomato-support">

      {isOpen && (
        <section className="support-window">

          <header className="support-header">
            <div className="support-heading">
              <div className="support-avatar">
                <Bot size={23} />
              </div>

              <div>
                <h3>Tomato AI Support</h3>
                <span>Customer assistance</span>
              </div>
            </div>

            <button
              className="support-close"
              onClick={() => setIsOpen(false)}
              aria-label="Close support"
            >
              <X size={21} />
            </button>
          </header>

          <div className="support-messages">
            {messages.map((message, index) => (
              <div
                key={index}
                className={`support-message ${message.role}`}
              >
                <div className="message-avatar">
                  {message.role === "assistant"
                    ? <Bot size={17} />
                    : <User size={17} />}
                </div>

                <div className="message-content">
                  <p>{message.text}</p>

                  {message.orderStatus && (
                    <small>
                      Order status: {message.orderStatus}
                    </small>
                  )}

                  {message.delayReason && (
                    <small>
                      Delay reason: {message.delayReason}
                    </small>
                  )}
                </div>
              </div>
            ))}

            {sending && (
              <div className="support-typing">
                <LoaderCircle size={17} className="support-spinner" />
                Tomato AI is thinking...
              </div>
            )}
          </div>

          <form className="support-form" onSubmit={sendMessage}>
            <input
              type="number"
              min="1"
              placeholder="Enter order ID"
              value={orderId}
              onChange={(e) => setOrderId(e.target.value)}
              required
            />

            <div className="support-input-row">
              <input
                type="text"
                placeholder="Ask about your order..."
                value={question}
                onChange={(e) => setQuestion(e.target.value)}
                required
              />

              <button
                type="submit"
                disabled={sending || !question.trim() || !orderId.trim()}
                aria-label="Send message"
              >
                {sending
                  ? <LoaderCircle size={19} className="support-spinner" />
                  : <Send size={19} />}
              </button>
            </div>
          </form>

        </section>
      )}

      <button
        className="support-floating-button"
        onClick={() => setIsOpen(!isOpen)}
        aria-label="Open AI customer support"
      >
        {isOpen ? <X size={25} /> : <MessageCircle size={25} />}
      </button>

    </div>
  );
}
