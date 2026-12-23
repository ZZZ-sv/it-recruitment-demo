package com.it_springboot.controller;

import com.it_springboot.dto.ChatMessageDTO;
import com.it_springboot.dto.ConversationDTO;
import com.it_springboot.entity.ChatMessage;
import com.it_springboot.mapper.ChatMessageMapper;
import com.it_springboot.service.ChatMessageService;
import com.it_springboot.util.JwtUtil;
import com.it_springboot.vo.ResultVO;
import com.it_springboot.websocket.ChatWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatMessageController {

    @Autowired
    private ChatMessageService chatMessageService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ChatMessageMapper chatMessageMapper;

    @Autowired
    private ChatWebSocketHandler chatWebSocketHandler;

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @GetMapping("/messages")
    public ResultVO<List<ChatMessageDTO>> getUserMessages(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            Integer userId = jwtUtil.getUserId(token);
            String userType = jwtUtil.getUserType(token);
            
            List<ChatMessageDTO> messages = chatMessageService.getUserMessages(userId, userType);
            
            return ResultVO.success(messages);
        } catch (Exception e) {
            return ResultVO.error("获取消息列表失败");
        }
    }

    @GetMapping("/conversation")
    public ResultVO<List<ChatMessageDTO>> getConversationMessages(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam Integer otherUserId,
            @RequestParam String otherUserType,
            @RequestParam Integer jobId) {
        try {
            String token = authHeader.replace("Bearer ", "");
            Integer userId = jwtUtil.getUserId(token);
            String userType = jwtUtil.getUserType(token);
            
            List<ChatMessageDTO> messages = chatMessageService.getConversationMessages(
                userId, userType, otherUserId, otherUserType, jobId
            );
            
            chatMessageService.markAsRead(otherUserId, otherUserType, userId, userType, jobId);
            
            return ResultVO.success(messages);
        } catch (Exception e) {
            return ResultVO.error("获取对话消息失败");
        }
    }

    @PostMapping("/mark-read")
    public ResultVO<Void> markAsRead(@RequestHeader("Authorization") String authHeader,
                                      @RequestBody Map<String, Object> request) {
        try {
            String token = authHeader.replace("Bearer ", "");
            Integer receiverId = jwtUtil.getUserId(token);
            String receiverType = jwtUtil.getUserType(token);
            
            Integer senderId = request.get("senderId") != null ? 
                ((Number) request.get("senderId")).intValue() : null;
            String senderType = (String) request.get("senderType");
            Integer jobId = request.get("jobId") != null ? 
                ((Number) request.get("jobId")).intValue() : null;
            
            chatMessageService.markAsRead(senderId, senderType, receiverId, receiverType, jobId);
            return ResultVO.success(null);
        } catch (Exception e) {
            return ResultVO.error("标记已读失败");
        }
    }

    @GetMapping("/unread")
    public ResultVO<List<ChatMessageDTO>> getUnreadMessages(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            Integer userId = jwtUtil.getUserId(token);
            String userType = jwtUtil.getUserType(token);
            
            List<ChatMessageDTO> messages = chatMessageService.getUnreadMessages(userId, userType);
            return ResultVO.success(messages);
        } catch (Exception e) {
            return ResultVO.error("获取未读消息失败");
        }
    }

    @GetMapping("/conversations")
    public ResultVO<List<ConversationDTO>> getConversations(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            Integer userId = jwtUtil.getUserId(token);
            String userType = jwtUtil.getUserType(token);
            
            List<ConversationDTO> conversations = chatMessageService.getConversations(userId, userType);
            
            return ResultVO.success(conversations);
        } catch (Exception e) {
            return ResultVO.error("获取对话列表失败");
        }
    }

    @PostMapping("/send")
    public ResultVO<Void> sendMessage(@RequestHeader("Authorization") String authHeader,
                                      @RequestBody Map<String, Object> request) {
        try {
            String token = authHeader.replace("Bearer ", "");
            Integer senderId = jwtUtil.getUserId(token);
            String senderType = jwtUtil.getUserType(token);
            
            Integer receiverId = request.get("receiverId") != null ? 
                ((Number) request.get("receiverId")).intValue() : null;
            String receiverType = (String) request.get("receiverType");
            String content = (String) request.get("content");
            Integer jobId = request.get("jobId") != null ? 
                ((Number) request.get("jobId")).intValue() : null;
            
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
            
            chatWebSocketHandler.broadcastToUser(receiverId, receiverType, 
                "{\"type\":\"message\"," +
                "\"id\":" + messageDTO.getId() + "," +
                "\"senderId\":" + messageDTO.getSenderId() + "," +
                "\"senderType\":\"" + messageDTO.getSenderType() + "\"," +
                "\"receiverId\":" + messageDTO.getReceiverId() + "," +
                "\"receiverType\":\"" + messageDTO.getReceiverType() + "\"," +
                "\"content\":\"" + messageDTO.getContent() + "\"," +
                "\"jobId\":" + (messageDTO.getJobId() != null ? messageDTO.getJobId() : "null") + "," +
                "\"createTime\":\"" + messageDTO.getCreateTime() + "\"," +
                "\"isRead\":" + messageDTO.getIsRead() + "}"
            );
            
            return ResultVO.success(null);
        } catch (Exception e) {
            return ResultVO.error("发送消息失败");
        }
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
}
