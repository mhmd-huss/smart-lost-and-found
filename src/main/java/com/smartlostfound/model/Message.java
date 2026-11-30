
package com.smartlostfound.model;

import java.time.LocalDateTime;

public class Message {

    private int id;
    private int conversationId;
    private int senderId;
    private String messageText;
    private LocalDateTime sentAt;
    private LocalDateTime readAt;

    public Message() {
    }

    public Message(int id, int conversationId, int senderId,
                   String messageText, LocalDateTime sentAt,
                   LocalDateTime readAt) {
        this.id = id;
        this.conversationId = conversationId;
        this.senderId = senderId;
        this.messageText = messageText;
        this.sentAt = sentAt;
        this.readAt = readAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getConversationId() {
        return conversationId;
    }

    public void setConversationId(int conversationId) {
        this.conversationId = conversationId;
    }

    public int getSenderId() {
        return senderId;
    }

    public void setSenderId(int senderId) {
        this.senderId = senderId;
    }

    public String getMessageText() {
        return messageText;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }

    public LocalDateTime getReadAt() {
        return readAt;
    }

    public void setReadAt(LocalDateTime readAt) {
        this.readAt = readAt;
    }
}
