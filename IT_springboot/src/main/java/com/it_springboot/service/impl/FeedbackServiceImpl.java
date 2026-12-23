package com.it_springboot.service.impl;

import com.it_springboot.entity.Feedback;
import com.it_springboot.mapper.FeedbackMapper;
import com.it_springboot.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FeedbackServiceImpl implements FeedbackService {

    @Autowired
    private FeedbackMapper feedbackMapper;

    @Override
    @Transactional
    public boolean submitFeedback(Long seekerId, String type, String content, String contact) {
        Feedback feedback = new Feedback();
        feedback.setSeekerId(seekerId);
        feedback.setType(type);
        feedback.setContent(content);
        feedback.setContact(contact);
        feedback.setStatus(0); // 0: 待处理
        feedback.setCreateTime(LocalDateTime.now());
        feedback.setIsRead(0); // 0: 未读
        
        return feedbackMapper.insert(feedback) > 0;
    }

    @Override
    public List<Feedback> getAllFeedbacks() {
        return feedbackMapper.findAll();
    }

    @Override
    public List<Feedback> getFeedbacksByStatus(Integer status) {
        return feedbackMapper.findByStatus(status);
    }

    @Override
    public Feedback getFeedbackById(Long id) {
        return feedbackMapper.findById(id);
    }

    @Override
    @Transactional
    public boolean updateStatus(Long id, Integer status) {
            Feedback feedback = feedbackMapper.findById(id);
            if (feedback == null) {
                return false;
            }
            // 已完成(2)状态不能修改
            if (feedback.getStatus() == 2) {
                return false;
            }
            return feedbackMapper.updateStatus(id, status) > 0;
        }

    @Override
        @Transactional
        public boolean replyFeedback(Long id, String replyContent, Long adminId) {
            Feedback feedback = feedbackMapper.findById(id);
            if (feedback == null) {
                return false;
            }
            feedback.setId(id);
            feedback.setReplyContent(replyContent);
            feedback.setReplyTime(LocalDateTime.now());
            feedback.setReplyAdminId(adminId);
            feedback.setIsRead(0); // 回复后重置为未读，让求职者知道有新回复
            
            // 回复后状态变为处理中(1)；如果是已完成(2)，保持原状态不变
            if (feedback.getStatus() != 2) {
                feedback.setStatus(1);
            }
            
            return feedbackMapper.updateReply(feedback) > 0;
        }

    @Override
    @Transactional
    public boolean markAsRead(Long id) {
        return feedbackMapper.updateIsRead(id) > 0;
    }

    @Override
    public Map<String, Object> getFeedbacksWithPage(Integer page, Integer pageSize, String searchType, String keyword) {
        Map<String, Object> result = new HashMap<>();
        int offset = (page - 1) * pageSize;
        
        List<Feedback> list = feedbackMapper.findWithPage(offset, pageSize, searchType, keyword);
        int total = feedbackMapper.count(searchType, keyword);
        
        result.put("list", list);
        result.put("total", total);
        return result;
    }

    @Override
    public List<Feedback> getFeedbacksBySeekerId(Long seekerId) {
        return feedbackMapper.findBySeekerId(seekerId);
    }
    
    @Override
    public Map<String, Object> getFeedbacksBySeekerIdWithPage(Long seekerId, Integer page, Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        int offset = (page - 1) * pageSize;
        
        List<Feedback> list = feedbackMapper.findBySeekerIdWithPage(seekerId, offset, pageSize);
        int total = feedbackMapper.countBySeekerId(seekerId);
        
        result.put("list", list);
        result.put("total", total);
        return result;
    }
}