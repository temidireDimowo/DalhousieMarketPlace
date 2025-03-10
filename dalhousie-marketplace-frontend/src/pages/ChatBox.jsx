import { useState, useEffect, useCallback } from "react";
import "../css/ChatBox.css";
import { FaTimes, FaPaperPlane, FaCommentDots } from "react-icons/fa";
import { BASE_URL } from "../constant_url";

const ChatBox = ({ buyerId = 1, sellerId = 2 }) => {
  const [messages, setMessages] = useState([]);
  const [newMessage, setNewMessage] = useState("");
  const [isSending, setIsSending] = useState(false);
  const [isChatVisible, setIsChatVisible] = useState(false);

  const fetchMessages = useCallback(async () => {
    try {
      const response = await fetch(
        `${BASE_URL}/api/messages/history/${buyerId}/${sellerId}`
      );
      if (!response.ok) {
        throw new Error("Failed to fetch messages");
      }
      const data = await response.json();
      setMessages(data);
    } catch (error) {
      console.error("Error fetching messages:", error);
    }
  }, [buyerId, sellerId]); 

  useEffect(() => {
    if (isChatVisible) {
      fetchMessages();
    }
  }, [isChatVisible, fetchMessages]); 

  const sendMessage = async () => {
    if (!newMessage.trim()) return;

    setIsSending(true);

    try {
      const response = await fetch(
        `${BASE_URL}/api/messages/send/${buyerId}/${sellerId}`,
        {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify({ content: newMessage }),
        }
      );

      if (!response.ok) {
        throw new Error("Failed to send message");
      }

      const sentMessage = await response.json();
      setMessages((prevMessages) => [...prevMessages, sentMessage]);
      setNewMessage("");
    } catch (error) {
      console.error("Error sending message:", error);
    } finally {
      setIsSending(false);
    }
  };

  const closeChatBox = () => {
    setIsChatVisible(false);
  };

  const openChatBox = () => {
    setIsChatVisible(true);
  };

  if (!isChatVisible) {
    return (
      <div className="chat-button" onClick={openChatBox}>
        <FaCommentDots />
      </div>
    );
  }

  return (
    <div className="chatbox">
      <div className="chat-header">
        <h3>Chat</h3>
        <button className="close-btn" onClick={closeChatBox}>
          <FaTimes />
        </button>
      </div>

      <div className="chat-messages">
        {messages.map((msg, index) => (
          <div
            key={index}
            className={`message ${msg.senderId === buyerId ? "sent" : "received"}`}
          >
            <div className="message-text">{msg.content}</div>
            <div className="message-timestamp">{new Date(msg.timestamp).toLocaleString()}</div>
          </div>
        ))}
      </div>

      <div className="chat-input">
        <input
          type="text"
          placeholder="Type a message..."
          value={newMessage}
          onChange={(e) => setNewMessage(e.target.value)}
        />
        <button className="send-btn" onClick={sendMessage} disabled={isSending}>
          <FaPaperPlane />
        </button>
      </div>
    </div>
  );
};

export default ChatBox;
