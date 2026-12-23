package com.it_springboot.mapper;

import com.it_springboot.entity.AiChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AiChatMessageMapper {
    int insert(AiChatMessage aiChatMessage);

    List<AiChatMessage> selectByUserId(@Param("userId") Long userId, @Param("userType") String userType);

    int deleteByUserId(@Param("userId") Long userId, @Param("userType") String userType);
}
