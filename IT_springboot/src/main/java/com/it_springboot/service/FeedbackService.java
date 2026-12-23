package com.it_springboot.service;

import com.it_springboot.entity.Feedback;

import java.util.List;
import java.util.Map;

public interface FeedbackService {
    boolean submitFeedback(Long seekerId, String type, String content, String contact);
    
    List<Feedback> getAllFeedbacks();
    
    List<Feedback> getFeedbacksByStatus(Integer status);
    
    Feedback getFeedbackById(Long id);
    
    boolean updateStatus(Long id, Integer status);
    
    boolean replyFeedback(Long id, String replyContent, Long adminId);
    
    boolean markAsRead(Long id);
    
    Map<String, Object> getFeedbacksWithPage(Integer page, Integer pageSize, String searchType, String keyword);
    
    List<Feedback> getFeedbacksBySeekerId(Long seekerId);
    
    Map<String, Object> getFeedbacksBySeekerIdWithPage(Long seekerId, Integer page, Integer pageSize);
}