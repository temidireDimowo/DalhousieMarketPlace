package com.dalhousie.dalhousie_marketplace_backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "user_preferences")
public class UserPreferences {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private boolean receiveMessages = true;
    private boolean receiveItems = true;
    private boolean receiveBids = true;
    public UserPreferences() {}

    // Parameterized Constructor
    public UserPreferences(User user, boolean receiveMessages, boolean receiveItems, boolean receiveBids) {
        this.user = user;
        this.receiveMessages = receiveMessages;
        this.receiveItems = receiveItems;
        this.receiveBids = receiveBids;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public boolean isReceiveMessages() {
        return receiveMessages;
    }

    public void setReceiveMessages(boolean receiveMessages) {
        this.receiveMessages = receiveMessages;
    }

    public boolean isReceiveItems() {
        return receiveItems;
    }

    public void setReceiveItems(boolean receiveItems) {
        this.receiveItems = receiveItems;
    }

    public boolean isReceiveBids() {
        return receiveBids;
    }

    public void setReceiveBids(boolean receiveBids) {
        this.receiveBids = receiveBids;
    }

}
