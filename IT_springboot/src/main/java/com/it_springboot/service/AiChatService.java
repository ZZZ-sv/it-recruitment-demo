package com.it_springboot.service;

import com.it_springboot.dto.AiChatRequest;
import com.it_springboot.dto.AiChatResponse;
import com.it_springboot.dto.AiChatMessageDTO;

import java.util.List;

public interface AiChatService {
    AiChatResponse chat(Long userId, String userType, AiChatRequest request);
    
    List<AiChatMessageDTO> getHistory(Long userId, String userType);
    
    boolean clearHistory(Long userId, String userType);
}
