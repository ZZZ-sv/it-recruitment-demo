package com.it_springboot.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.it_springboot.dto.ChatMessageDTO;
import com.it_springboot.entity.ChatMessage;
import com.it_springboot.mapper.ChatMessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    @Autowired
    private ChatMessageMapper chatMessageMapper;

    private static final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Integer userId = (Integer) session.getAttributes().get("userId");
        String userType = (String) session.getAttributes().get("userType");
        String sessionKey = userType + ":" + userId;
        
        sessions.put(sessionKey, session);
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        
        try {
            Map<String, Object> messageData = objectMapper.readValue(payload, Map.class);
            String type = (String) messageData.get("type");
            
            if ("message".equals(type)) {
                handleChatMessage(session, messageData);
            } else if ("mark_read".equals(type)) {
                handleMarkRead(session, messageData);
            } else if ("get_history".equals(type)) {
                handleGetHistory(session, messageData);
            }
        } catch (Exception e) {
            sendErrorMessage(session, "消息格式错误");
        }
    }

    private void handleChatMessage(WebSocketSession session, Map<String, Object> messageData) throws IOException {
        Integer senderId = (Integer) session.getAttributes().get("userId");
        String senderType = (String) session.getAttributes().get("userType");
        
        Integer receiverId = ((Number) messageData.get("receiverId")).intValue();
        String receiverType = (String) messageData.get("receiverType");
        String content = (String) messageData.get("content");
        Integer jobId = messageData.get("jobId") != null ? ((Number) messageData.get("jobId")).intValue() : null;
        
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setSenderId(senderId);
        chatMessage.setSenderType(senderType);
        chatMessage.setReceiverId(receiverId);
        chatMessage.setReceiverType(receiverType);
        chatMessage.setContent(content);
        chatMessage.setJobId(jobId);
        chatMessage.setCreateTime(LocalDateTime.now());
        chatMessage.setIsRead(0);
        
        chatMessageMapper.insert(chatMessage);
        
        ChatMessageDTO messageDTO = convertToDTO(chatMessage);
        
        String receiverKey = receiverType + ":" + receiverId;
        WebSocketSession receiverSession = sessions.get(receiverKey);
        
        if (receiverSession != null && receiverSession.isOpen()) {
            receiverSession.sendMessage(new TextMessage(objectMapper.writeValueAsString(messageDTO)));
        }
        
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(messageDTO)));
    }

    private void handleMarkRead(WebSocketSession session, Map<String, Object> messageData) {
        Integer receiverId = (Integer) session.getAttributes().get("userId");
        String receiverType = (String) session.getAttributes().get("userType");
        
        Integer senderId = messageData.get("senderId") != null ? ((Number) messageData.get("senderId")).intValue() : null;
        String senderType = (String) messageData.get("senderType");
        Integer jobId = messageData.get("jobId") != null ? ((Number) messageData.get("jobId")).intValue() : null;
        
        chatMessageMapper.updateReadStatus(senderId, senderType, receiverId, receiverType, jobId);
    }

    private void handleGetHistory(WebSocketSession session, Map<String, Object> messageData) throws IOException {
        Integer userId = (Integer) session.getAttributes().get("userId");
        String userType = (String) session.getAttributes().get("userType");
        
        Integer otherUserId = messageData.get("otherUserId") != null ? ((Number) messageData.get("otherUserId")).intValue() : null;
        String otherUserType = (String) messageData.get("otherUserType");
        Integer jobId = messageData.get("jobId") != null ? ((Number) messageData.get("jobId")).intValue() : null;
        
        if (otherUserId != null && otherUserType != null) {
            java.util.List<ChatMessageDTO> messages = chatMessageMapper.selectByConversation(
                userId, userType, otherUserId, otherUserType, jobId
            );
            
            Map<String, Object> response = Map.of(
                "type", "history",
                "messages", messages
            );
            
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Integer userId = (Integer) session.getAttributes().get("userId");
        String userType = (String) session.getAttributes().get("userType");
        String sessionKey = userType + ":" + userId;
        
        sessions.remove(sessionKey);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        Integer userId = (Integer) session.getAttributes().get("userId");
        String userType = (String) session.getAttributes().get("userType");
        String sessionKey = userType + ":" + userId;
        
        sessions.remove(sessionKey);
    }

    private ChatMessageDTO convertToDTO(ChatMessage chatMessage) {
        ChatMessageDTO dto = new ChatMessageDTO();
        dto.setType("message");
        dto.setId(chatMessage.getId());
        dto.setSenderId(chatMessage.getSenderId());
        dto.setSenderType(chatMessage.getSenderType());
        dto.setReceiverId(chatMessage.getReceiverId());
        dto.setReceiverType(chatMessage.getReceiverType());
        dto.setContent(chatMessage.getContent());
        dto.setJobId(chatMessage.getJobId());
        dto.setCreateTime(chatMessage.getCreateTime().format(formatter));
        dto.setIsRead(chatMessage.getIsRead());
        
        try {
            Map<String, Object> avatarInfo = chatMessageMapper.getAvatarInfo(
                chatMessage.getSenderId(), chatMessage.getSenderType(),
                chatMessage.getReceiverId(), chatMessage.getReceiverType()
            );
            if (avatarInfo != null) {
                dto.setSenderAvatar((String) avatarInfo.get("senderAvatar"));
                dto.setReceiverAvatar((String) avatarInfo.get("receiverAvatar"));
            }
        } catch (Exception e) {
        }
        
        return dto;
    }

    private void sendErrorMessage(WebSocketSession session, String errorMessage) {
        try {
            Map<String, Object> errorResponse = Map.of(
                "type", "error",
                "message", errorMessage
            );
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(errorResponse)));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void broadcastToUser(Integer userId, String userType, String message) {
        String sessionKey = userType + ":" + userId;
        WebSocketSession session = sessions.get(sessionKey);
        
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(message));
            } catch (IOException e) {
            }
        }
    }
}
