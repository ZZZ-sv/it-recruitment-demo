package com.it_springboot.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {
    private Long id;
    private Integer senderId;
    private String senderType;
    private Integer receiverId;
    private String receiverType;
    private String content;
    private Integer jobId;
    private LocalDateTime createTime;
    private Integer isRead;
}
