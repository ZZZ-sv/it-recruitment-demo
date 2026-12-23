package com.it_springboot.dto;

import lombok.Data;

@Data
public class ConversationDTO {
    private Integer userId;
    private String name;
    private String avatar;
    private String lastMessage;
    private String lastMessageTime;
    private Integer unreadCount;
    private String status;
    private Integer jobId;
}
