package com.it_springboot.service.impl;

import com.it_springboot.dto.ChatMessageDTO;
import com.it_springboot.dto.ConversationDTO;
import com.it_springboot.mapper.ChatMessageMapper;
import com.it_springboot.service.ChatMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatMessageServiceImpl implements ChatMessageService {

    @Autowired
    private ChatMessageMapper chatMessageMapper;

    @Override
    public List<ChatMessageDTO> getUserMessages(Integer userId, String userType) {
        return chatMessageMapper.selectByUserId(userId, userType);
    }

    @Override
    public List<ChatMessageDTO> getConversationMessages(Integer userId, String userType, Integer otherUserId, String otherUserType, Integer jobId) {
        return chatMessageMapper.selectByConversation(userId, userType, otherUserId, otherUserType, jobId);
    }

    @Override
    public void markAsRead(Integer senderId, String senderType, Integer receiverId, String receiverType, Integer jobId) {
        chatMessageMapper.updateReadStatus(senderId, senderType, receiverId, receiverType, jobId);
    }

    @Override
    public List<ChatMessageDTO> getUnreadMessages(Integer userId, String userType) {
        return chatMessageMapper.selectUnreadMessages(userId, userType);
    }

    @Override
    public List<ConversationDTO> getConversations(Integer userId, String userType) {
        return chatMessageMapper.selectConversations(userId, userType);
    }
}
