package com.it_springboot.controller;

import com.it_springboot.entity.Feedback;
import com.it_springboot.service.FeedbackService;
import com.it_springboot.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
@CrossOrigin
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    /**
     * 求职者提交意见反馈
     */
    @PostMapping("/submit")
    public ResultVO<?> submitFeedback(@RequestBody Map<String, Object> request,
                                      @RequestAttribute("userId") Long userId,
                                      @RequestAttribute("userType") String userType) {
        // 只有求职者可以提交反馈
        if (!"jobseeker".equals(userType)) {
            return ResultVO.error(403, "只有求职者可以提交意见反馈");
        }
        
        String type = (String) request.get("type");
        String content = (String) request.get("content");
        String contact = (String) request.get("contact");

        if (type == null || type.trim().isEmpty()) {
            return ResultVO.error("请选择反馈类型");
        }
        if (content == null || content.trim().isEmpty()) {
            return ResultVO.error("请填写反馈内容");
        }

        boolean success = feedbackService.submitFeedback(userId, type, content, contact);
        if (success) {
            return ResultVO.success("反馈提交成功");
        }
        return ResultVO.error("反馈提交失败");
    }

    /**
     * 管理员获取反馈列表（支持分页和搜索）
     */
    @GetMapping("/list")
    public ResultVO<?> getAllFeedbacks(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String searchType,
            @RequestParam(required = false) String keyword) {
        Map<String, Object> result = feedbackService.getFeedbacksWithPage(page, pageSize, searchType, keyword);
        return ResultVO.success(result);
    }

    /**
     * 根据状态获取反馈列表
     */
    @GetMapping("/list/status/{status}")
    public ResultVO<?> getFeedbacksByStatus(@PathVariable Integer status) {
        List<Feedback> feedbacks = feedbackService.getFeedbacksByStatus(status);
        return ResultVO.success(feedbacks);
    }

    /**
     * 获取单个反馈详情
     */
    @GetMapping("/{id}")
    public ResultVO<?> getFeedbackById(@PathVariable Long id) {
        Feedback feedback = feedbackService.getFeedbackById(id);
        if (feedback != null) {
            return ResultVO.success(feedback);
        }
        return ResultVO.error("反馈不存在");
    }

    /**
     * 更新反馈状态
     */
    @PutMapping("/{id}/status")
    public ResultVO<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> request) {
        Integer status = request.get("status");
        if (status == null) {
            return ResultVO.error("请提供状态值");
        }

        boolean success = feedbackService.updateStatus(id, status);
        if (success) {
            return ResultVO.success("状态更新成功");
        }
        return ResultVO.error("已完成状态不能修改");
    }

    /**
     * 管理员回复反馈
     */
    @PutMapping("/{id}/reply")
    public ResultVO<?> replyFeedback(@PathVariable Long id, 
                                      @RequestBody Map<String, String> request,
                                      HttpServletRequest httpRequest) {
        String replyContent = request.get("replyContent");
        if (replyContent == null || replyContent.trim().isEmpty()) {
            return ResultVO.error("请填写回复内容");
        }
        
        // 获取当前登录管理员ID
        Long adminId = (Long) httpRequest.getAttribute("userId");

        boolean success = feedbackService.replyFeedback(id, replyContent, adminId);
        if (success) {
            return ResultVO.success("回复成功");
        }
        return ResultVO.error("回复失败");
    }

    /**
     * 标记反馈为已读
     */
    @PutMapping("/{id}/read")
    public ResultVO<?> markAsRead(@PathVariable Long id) {
        boolean success = feedbackService.markAsRead(id);
        if (success) {
            return ResultVO.success("标记已读成功");
        }
        return ResultVO.error("标记已读失败");
    }

    /**
     * 求职者获取自己的反馈列表（支持分页）
     */
    @GetMapping("/my")
    public ResultVO<?> getMyFeedbacks(@RequestAttribute("userId") Long userId,
                                      @RequestAttribute("userType") String userType,
                                      @RequestParam(defaultValue = "1") Integer page,
                                      @RequestParam(defaultValue = "5") Integer pageSize) {
        if (!"jobseeker".equals(userType)) {
            return ResultVO.error(403, "只有求职者可以查看自己的反馈");
        }
        
        Map<String, Object> result = feedbackService.getFeedbacksBySeekerIdWithPage(userId, page, pageSize);
        return ResultVO.success(result);
    }
}