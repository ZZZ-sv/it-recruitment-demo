package com.it_springboot.mapper;

import com.it_springboot.dto.ChatMessageDTO;
import com.it_springboot.dto.ConversationDTO;
import com.it_springboot.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ChatMessageMapper {

    int insert(ChatMessage chatMessage);

    ChatMessage selectById(Long id);

    List<ChatMessageDTO> selectByUserId(@Param("userId") Integer userId, @Param("userType") String userType);

    List<ChatMessageDTO> selectByConversation(@Param("userId") Integer userId, 
                                               @Param("userType") String userType,
                                               @Param("otherUserId") Integer otherUserId,
                                               @Param("otherUserType") String otherUserType,
                                               @Param("jobId") Integer jobId);

    int updateReadStatus(@Param("senderId") Integer senderId, 
                        @Param("senderType") String senderType,
                        @Param("receiverId") Integer receiverId, 
                        @Param("receiverType") String receiverType,
                        @Param("jobId") Integer jobId);

    List<ChatMessageDTO> selectUnreadMessages(@Param("userId") Integer userId, 
                                             @Param("userType") String userType);

    List<ConversationDTO> selectConversations(@Param("userId") Integer userId, 
                                             @Param("userType") String userType);

    java.util.Map<String, Object> getAvatarInfo(@Param("senderId") Integer senderId,
                                               @Param("senderType") String senderType,
                                               @Param("receiverId") Integer receiverId,
                                               @Param("receiverType") String receiverType);
}
