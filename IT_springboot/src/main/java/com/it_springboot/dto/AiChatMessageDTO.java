package com.it_springboot.dto;

import lombok.Data;
import java.util.Date;

@Data
public class AiChatMessageDTO {
    private Long id;
    private String role;
    private String content;
    private Date createTime;
}
