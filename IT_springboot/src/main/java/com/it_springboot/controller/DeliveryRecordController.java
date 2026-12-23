package com.it_springboot.controller;

import com.it_springboot.dto.AdminDeliveryDTO;
import com.it_springboot.dto.DeliveryRecordDTO;
import com.it_springboot.dto.JobDeliveryGroupDTO;
import com.it_springboot.entity.DeliveryRecord;
import com.it_springboot.service.DeliveryRecordService;
import com.it_springboot.vo.ResultVO;
import com.it_springboot.websocket.ChatWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/delivery")
public class DeliveryRecordController {

    @Autowired
    private DeliveryRecordService deliveryRecordService;

    @Autowired
    private ChatWebSocketHandler chatWebSocketHandler;

    @PostMapping("/deliver")
    public ResultVO<String> deliverResume(HttpServletRequest request, @RequestBody Map<String, Long> requestBody) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long seekerId = (Long) request.getAttribute("userId");
            if (seekerId == null) {
                return ResultVO.error(401, "未登录");
            }

            Long positionId = requestBody.get("positionId");
            Long resumeId = requestBody.get("resumeId");

            if (positionId == null || resumeId == null) {
                return ResultVO.error(400, "参数不完整");
            }

            boolean success = deliveryRecordService.deliverResume(seekerId, positionId, resumeId);
            if (success) {
                return ResultVO.success("投递成功", null);
            } else {
                return ResultVO.error(400, "投递失败，可能已经投递过该职位");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "投递失败");
        }
    }

    @GetMapping("/my-deliveries")
    public ResultVO<List<DeliveryRecordDTO>> getMyDeliveries(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long seekerId = (Long) request.getAttribute("userId");
            if (seekerId == null) {
                return ResultVO.error(401, "未登录");
            }

            List<DeliveryRecordDTO> deliveryRecords = deliveryRecordService.getDeliveryRecordsWithDetails(seekerId);
            return ResultVO.success("获取投递记录成功", deliveryRecords);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取投递记录失败");
        }
    }

    @DeleteMapping("/cancel")
    public ResultVO<String> cancelDelivery(HttpServletRequest request, @RequestBody Map<String, Long> requestBody) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long seekerId = (Long) request.getAttribute("userId");
            if (seekerId == null) {
                return ResultVO.error(401, "未登录");
            }

            Long positionId = requestBody.get("positionId");

            if (positionId == null) {
                return ResultVO.error(400, "参数不完整");
            }

            boolean success = deliveryRecordService.cancelDelivery(seekerId, positionId);
            if (success) {
                return ResultVO.success("取消投递成功", null);
            } else {
                return ResultVO.error(400, "取消投递失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "取消投递失败");
        }
    }

    @GetMapping("/check")
    public ResultVO<Map<String, Object>> checkDelivery(HttpServletRequest request, @RequestParam Long positionId) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long seekerId = (Long) request.getAttribute("userId");
            if (seekerId == null) {
                return ResultVO.error(401, "未登录");
            }

            if (positionId == null) {
                return ResultVO.error(400, "参数不完整");
            }

            boolean hasDelivered = deliveryRecordService.hasDelivered(seekerId, positionId);
            Map<String, Object> result = new HashMap<>();
            result.put("hasDelivered", hasDelivered);

            return ResultVO.success("检查投递状态成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "检查投递状态失败");
        }
    }

    @GetMapping("/company-deliveries")
    public ResultVO<List<JobDeliveryGroupDTO>> getCompanyDeliveries(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"company".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long companyId = (Long) request.getAttribute("companyId");
            if (companyId == null) {
                return ResultVO.error(401, "未登录");
            }

            List<JobDeliveryGroupDTO> deliveryGroups = deliveryRecordService.getCompanyDeliveryRecordsGroupedByJob(companyId);
            return ResultVO.success("获取企业投递记录成功", deliveryGroups);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取企业投递记录失败");
        }
    }

    @GetMapping("/company-deliveries-with-match")
    public ResultVO<List<JobDeliveryGroupDTO>> getCompanyDeliveriesWithMatch(HttpServletRequest request, @RequestParam Long positionId) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"company".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long companyId = (Long) request.getAttribute("companyId");
            if (companyId == null) {
                return ResultVO.error(401, "未登录");
            }

            if (positionId == null) {
                return ResultVO.error(400, "岗位ID不能为空");
            }

            List<JobDeliveryGroupDTO> deliveryGroups = deliveryRecordService.getCompanyDeliveryRecordsGroupedByJobWithMatch(companyId, positionId);
            return ResultVO.success("获取企业投递记录成功", deliveryGroups);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取企业投递记录失败");
        }
    }

    @PostMapping("/interested")
    public ResultVO<String> markInterested(HttpServletRequest request, @RequestBody Map<String, Long> requestBody) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"company".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long companyId = (Long) request.getAttribute("companyId");
            if (companyId == null) {
                return ResultVO.error(401, "未登录");
            }

            Long deliveryId = requestBody.get("deliveryId");
            if (deliveryId == null) {
                return ResultVO.error(400, "参数不完整");
            }

            boolean success = deliveryRecordService.markInterested(companyId, deliveryId);
            if (success) {
                return ResultVO.success("标记成功", null);
            } else {
                return ResultVO.error(400, "标记失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "标记失败");
        }
    }

    @PostMapping("/suitable")
    public ResultVO<String> markSuitable(HttpServletRequest request, @RequestBody Map<String, Long> requestBody) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"company".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long companyId = (Long) request.getAttribute("companyId");
            if (companyId == null) {
                return ResultVO.error(401, "未登录");
            }

            Long deliveryId = requestBody.get("deliveryId");
            if (deliveryId == null) {
                return ResultVO.error(400, "参数不完整");
            }

            boolean success = deliveryRecordService.markSuitable(companyId, deliveryId);
            if (success) {
                return ResultVO.success("标记成功", null);
            } else {
                return ResultVO.error(400, "标记失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "标记失败");
        }
    }

    @PostMapping("/unsuitable")
    public ResultVO<String> markUnsuitable(HttpServletRequest request, @RequestBody Map<String, Long> requestBody) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"company".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long companyId = (Long) request.getAttribute("companyId");
            if (companyId == null) {
                return ResultVO.error(401, "未登录");
            }

            Long deliveryId = requestBody.get("deliveryId");
            if (deliveryId == null) {
                return ResultVO.error(400, "参数不完整");
            }

            boolean success = deliveryRecordService.markUnsuitable(companyId, deliveryId);
            if (success) {
                return ResultVO.success("标记成功", null);
            } else {
                return ResultVO.error(400, "标记失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "标记失败");
        }
    }

    @PostMapping("/interviewing")
    public ResultVO<String> markInterviewing(HttpServletRequest request, @RequestBody Map<String, Long> requestBody) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"company".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long companyId = (Long) request.getAttribute("companyId");
            if (companyId == null) {
                return ResultVO.error(401, "未登录");
            }

            Long deliveryId = requestBody.get("deliveryId");
            if (deliveryId == null) {
                return ResultVO.error(400, "参数不完整");
            }

            boolean success = deliveryRecordService.markInterviewing(companyId, deliveryId);
            if (success) {
                return ResultVO.success("标记成功", null);
            } else {
                return ResultVO.error(400, "标记失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "标记失败");
        }
    }

    @PostMapping("/hired")
    public ResultVO<String> markHired(HttpServletRequest request, @RequestBody Map<String, Long> requestBody) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"company".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long companyId = (Long) request.getAttribute("companyId");
            if (companyId == null) {
                return ResultVO.error(401, "未登录");
            }

            Long deliveryId = requestBody.get("deliveryId");
            if (deliveryId == null) {
                return ResultVO.error(400, "参数不完整");
            }

            boolean success = deliveryRecordService.markHired(companyId, deliveryId);
            if (success) {
                DeliveryRecord deliveryRecord = deliveryRecordService.getDeliveryRecordById(deliveryId);
                if (deliveryRecord != null) {
                    String message = "恭喜您！我们很高兴地通知您，经过面试评估，我们决定录用您。";
                    Integer seekerId = deliveryRecord.getSeekerId().intValue();
                    Integer positionId = deliveryRecord.getPositionId().intValue();
                    
                    chatWebSocketHandler.broadcastToUser(
                        seekerId, 
                        "jobseeker", 
                        "{\"type\":\"message\",\"content\":\"" + message + "\",\"senderId\":" + companyId + ",\"senderType\":\"company\",\"receiverId\":" + seekerId + ",\"receiverType\":\"jobseeker\",\"jobId\":" + positionId + ",\"createTime\":\"" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "\",\"isRead\":0}"
                    );
                }
                return ResultVO.success("标记成功", null);
            } else {
                return ResultVO.error(400, "标记失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "标记失败");
        }
    }

    @GetMapping("/interviewing-records")
    public ResultVO<List<JobDeliveryGroupDTO>> getInterviewingRecords(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"company".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long companyId = (Long) request.getAttribute("companyId");
            if (companyId == null) {
                return ResultVO.error(401, "未登录");
            }

            List<JobDeliveryGroupDTO> deliveryGroups = deliveryRecordService.getCompanyInterviewingRecordsGroupedByJob(companyId);
            return ResultVO.success("获取面试中记录成功", deliveryGroups);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取面试中记录失败");
        }
    }

    @GetMapping("/hired-records")
    public ResultVO<List<JobDeliveryGroupDTO>> getHiredRecords(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"company".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long companyId = (Long) request.getAttribute("companyId");
            if (companyId == null) {
                return ResultVO.error(401, "未登录");
            }

            List<JobDeliveryGroupDTO> deliveryGroups = deliveryRecordService.getCompanyHiredRecordsGroupedByJob(companyId);
            return ResultVO.success("获取已录用记录成功", deliveryGroups);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取已录用记录失败");
        }
    }

    @GetMapping("/admin-all")
    public ResultVO<Map<String, Object>> getAllDeliveryRecordsForAdmin(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String searchType) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Map<String, Object> result = deliveryRecordService.getAllDeliveryRecordsForAdmin(page, pageSize, keyword, searchType);
            return ResultVO.success("获取所有投递记录成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取所有投递记录失败");
        }
    }
}
