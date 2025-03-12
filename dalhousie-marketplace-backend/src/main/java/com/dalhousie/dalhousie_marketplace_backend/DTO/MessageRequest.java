package com.dalhousie.dalhousie_marketplace_backend.DTO;

public class MessageRequest {
    private String content;
    private Long senderId;
    private Long listingId;
    
    public String getContent() {
        return content;
    }   

    public void setContent(String content) {
        this.content = content;
    }

    public Long getSenderId() {
        return senderId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public Long getListingId() {
        return listingId;
    }

    public void setListingId(Long listingId) {
        this.listingId = listingId;
    }
}
