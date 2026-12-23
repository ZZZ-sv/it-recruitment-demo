package com.it_springboot.dto;

import lombok.Data;
import java.util.List;

@Data
public class AiChatResponse {
    private String reply;
    private List<AiChatMessageDTO> history;
}
