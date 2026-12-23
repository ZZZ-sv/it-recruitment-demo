package com.it_springboot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageDTO {
    private String type;
    private Long id;
    private Integer senderId;
    private String senderType;
    private Integer receiverId;
    private String receiverType;
    private String content;
    private Integer jobId;
    private String createTime;
    private Integer isRead;
    private String senderName;
    private String receiverName;
    private String senderAvatar;
    private String receiverAvatar;
}
