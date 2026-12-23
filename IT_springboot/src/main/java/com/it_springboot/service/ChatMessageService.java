package com.it_springboot.service;

import com.it_springboot.dto.ChatMessageDTO;
import com.it_springboot.dto.ConversationDTO;

import java.util.List;

public interface ChatMessageService {

    List<ChatMessageDTO> getUserMessages(Integer userId, String userType);

    List<ChatMessageDTO> getConversationMessages(Integer userId, String userType, Integer otherUserId, String otherUserType, Integer jobId);

    void markAsRead(Integer senderId, String senderType, Integer receiverId, String receiverType, Integer jobId);

    List<ChatMessageDTO> getUnreadMessages(Integer userId, String userType);

    List<ConversationDTO> getConversations(Integer userId, String userType);
}
