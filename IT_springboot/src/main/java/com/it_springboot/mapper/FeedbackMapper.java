package com.it_springboot.mapper;

import com.it_springboot.entity.Feedback;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface FeedbackMapper {
    int insert(Feedback feedback);
    
    List<Feedback> findAll();
    
    List<Feedback> findByStatus(Integer status);
    
    Feedback findById(Long id);
    
    int updateStatus(Long id, Integer status);
    
    int updateReply(Feedback feedback);
    
    int updateIsRead(Long id);
    
    List<Feedback> findWithPage(Integer offset, Integer pageSize, String searchType, String keyword);
    
    int count(String searchType, String keyword);
    
    List<Feedback> findBySeekerId(Long seekerId);
    
    List<Feedback> findBySeekerIdWithPage(Long seekerId, Integer offset, Integer pageSize);
    
    int countBySeekerId(Long seekerId);
}