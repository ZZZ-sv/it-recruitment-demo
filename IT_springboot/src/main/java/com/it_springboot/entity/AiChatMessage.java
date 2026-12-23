package com.it_springboot.entity;

import lombok.Data;
import java.util.Date;

@Data
public class AiChatMessage {
    private Long id;
    private Long userId;
    private String userType;
    private String role;
    private String content;
    private Date createTime;
}
