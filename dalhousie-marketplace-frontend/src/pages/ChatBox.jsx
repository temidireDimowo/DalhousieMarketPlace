import React, { useState, useEffect, useRef, useCallback } from "react";
import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";
import axios from "axios";
import "../css/ChatBox.css";

const ChatBox = ({ senderId, listingId, receiverId }) => {
  const [messages, setMessages] = useState([]);
  const [newMessage, setNewMessage] = useState("");
  const [isConnected, setIsConnected] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);
  const [isChatOpen, setIsChatOpen] = useState(false); // ✅ Controls visibility of chatbox
  const stompClientRef = useRef(null);
  const messagesEndRef = useRef(null);

  // Convert IDs to numbers
  const fixedSenderId = Number(senderId);
  const fixedReceiverId = Number(receiverId);
  const fixedListingId = Number(listingId);

  console.log("ChatBox Props - senderId:", fixedSenderId, "receiverId:", fixedReceiverId, "listingId:", fixedListingId);

  // Validate sender & receiver
  useEffect(() => {
    if (fixedSenderId === fixedReceiverId) {
      setError("You cannot message yourself");
    } else {
      setError(null);
    }
  }, [fixedSenderId, fixedReceiverId]);

  // Conversation ID
  const conversationId = `${Math.min(fixedSenderId, fixedReceiverId)}_${Math.max(fixedSenderId, fixedReceiverId)}_${fixedListingId}`;
  console.log("✅ Conversation ID:", conversationId);

  // Scroll to bottom when new messages arrive
  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  // Fetch message history
  const fetchMessageHistory = useCallback(async () => {
    if (!senderId || !receiverId || !listingId || error) return;

    setIsLoading(true);
    try {
      console.log(`Fetching messages for conversation: ${conversationId}`);
      const response = await axios.get(
        `http://localhost:8080/api/messages/history/${conversationId}`,
        { withCredentials: true }
      );

      if (response.status === 204 || response.data === "") {
        console.log("No messages found for this conversation");
        setMessages([]);
        return;
      }

      setMessages(response.data);
    } catch (error) {
      console.error("❌ Error fetching messages:", error);
      setMessages([]);
    } finally {
      setIsLoading(false);
    }
  }, [conversationId, senderId, receiverId, listingId, error]);

  // WebSocket Connection
  const connectWebSocket = useCallback(() => {
    if (!senderId || !receiverId || !listingId || error) return;

    if (stompClientRef.current && stompClientRef.current.connected) {
      setIsConnected(true);
      return;
    }

    const socket = new SockJS("http://localhost:8080/ws", null, { withCredentials: true });
    const stompClient = new Client({
      webSocketFactory: () => socket,
      reconnectDelay: 5000,
      debug: (str) => console.log("STOMP Debug:", str),
      onConnect: () => {
        setIsConnected(true);
        stompClient.subscribe(`/topic/messages/${conversationId}`, (message) => {
          try {
            const receivedMessage = JSON.parse(message.body);
            setMessages((prev) => (prev.some((m) => m.id === receivedMessage.id) ? prev : [...prev, receivedMessage]));
          } catch (error) {
            console.error("⚠️ Error processing WebSocket message:", error);
          }
        });
      },
      onStompError: (frame) => {
        setIsConnected(false);
      },
      onWebSocketClose: () => {
        setIsConnected(false);
      },
    });

    stompClient.activate();
    stompClientRef.current = stompClient;
  }, [conversationId, senderId, receiverId, listingId, error]);

  // Lifecycle Hooks
  useEffect(() => {
    if (isChatOpen) {
      fetchMessageHistory();
      connectWebSocket();
    }

    return () => {
      if (stompClientRef.current) {
        stompClientRef.current.deactivate();
        setIsConnected(false);
      }
    };
  }, [isChatOpen, fetchMessageHistory, connectWebSocket, error]);

  // Send Message
  const sendMessage = async () => {
    if (!newMessage.trim() || !senderId || !receiverId || !listingId) return;

    if (fixedSenderId === fixedReceiverId) {
      alert("You cannot message yourself.");
      return;
    }

    try {
      const tempMessage = {
        id: `temp_${Date.now()}`,
        content: newMessage,
        timestamp: new Date().toISOString(),
        sender: { userId: senderId },
        temporary: true,
      };

      setMessages((prev) => [...prev, tempMessage]);
      setNewMessage("");

      await axios.post(`http://localhost:8080/api/messages/send`, {
        senderId,
        receiverId,
        listingId,
        content: newMessage,
      }, { withCredentials: true });

      console.log("✅ Message sent successfully");
    } catch (error) {
      console.error("⚠️ Error sending message:", error);
      alert("Failed to send message. Please try again.");
    }
  };

  // Handle closing chat
  const handleCloseChat = () => {
    setIsChatOpen(false); // ✅ Hides chatbox instead of reloading
  };

  return (
    <>
      {!isChatOpen && (
        <button className="chat-button" onClick={() => setIsChatOpen(true)}>
          Chat
        </button>
      )}

      {isChatOpen && (
        <div className="chatbox">
          <div className="chat-header">
            <span>Chat {isConnected ? "✓" : "⚠️"}</span>
            <button className="close-btn" onClick={handleCloseChat}>✖</button>
          </div>

          <div className="chat-messages">
            {isLoading ? (
              <p>Loading messages...</p>
            ) : messages.length > 0 ? (
              messages.map((msg, index) => {
                const formattedTime = new Date(msg.timestamp).toLocaleTimeString([], {
                  hour: "2-digit",
                  minute: "2-digit",
                  hour12: true,
                });

                return (
                  <div
                    key={`${msg.id || index}-${msg.timestamp}`}
                    className={`message ${Number(msg.sender?.userId) === Number(senderId) ? "sent" : "received"}`}
                  >
                    <p>{msg.content}</p>
                    <span>{formattedTime}</span>
                  </div>
                );
              })
            ) : (
              <p>No messages yet.</p>
            )}
            <div ref={messagesEndRef} />
          </div>

          <div className="chat-input">
            <input type="text" value={newMessage} onChange={(e) => setNewMessage(e.target.value)} />
            <button className="send-btn" onClick={sendMessage} disabled={!isConnected || !newMessage.trim()}>
              Send
            </button>
          </div>
        </div>
      )}
    </>
  );
};

export default ChatBox;
