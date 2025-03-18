package com.dalhousie.dalhousie_marketplace_backend.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ConversationDTO {
    private String conversationId;
    private Long buyerId;
    private String buyerName;
    private String lastMessage;
    private String timestamp;
    private Long listingId;
    private String listingTitle;
}
