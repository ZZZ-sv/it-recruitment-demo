package com.it_springboot.controller;

import com.it_springboot.entity.JobCollect;
import com.it_springboot.entity.JobPosition;
import com.it_springboot.mapper.JobCollectMapper;
import com.it_springboot.mapper.JobPositionMapper;
import com.it_springboot.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/job-collect")
public class JobCollectController {

    @Autowired
    private JobCollectMapper jobCollectMapper;

    @Autowired
    private JobPositionMapper jobPositionMapper;

    @PostMapping("/add")
    public ResultVO<String> addCollect(HttpServletRequest request, @RequestBody Map<String, Object> requestBody) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            Long positionId = ((Number) requestBody.get("positionId")).longValue();

            if (positionId == null) {
                return ResultVO.error(400, "参数不完整");
            }

            JobCollect existingCollect = jobCollectMapper.findBySeekerAndPosition(userId, positionId);
            if (existingCollect != null) {
                return ResultVO.error(400, "已收藏");
            }

            JobCollect jobCollect = new JobCollect(userId, positionId);
            int rows = jobCollectMapper.insert(jobCollect);
            if (rows > 0) {
                // 增加职位收藏量
                jobPositionMapper.incrementCollectCount(positionId);
                return ResultVO.success("收藏成功", null);
            } else {
                return ResultVO.error(500, "收藏失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "收藏失败");
        }
    }

    @DeleteMapping("/remove")
    public ResultVO<String> removeCollect(HttpServletRequest request, @RequestBody Map<String, Object> requestBody) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            Long positionId = ((Number) requestBody.get("positionId")).longValue();

            if (positionId == null) {
                return ResultVO.error(400, "参数不完整");
            }

            int rows = jobCollectMapper.delete(userId, positionId);
            if (rows > 0) {
                // 减少职位收藏量
                jobPositionMapper.decrementCollectCount(positionId);
                return ResultVO.success("取消收藏成功", null);
            } else {
                return ResultVO.error(404, "收藏不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "取消收藏失败");
        }
    }

    @GetMapping("/check")
    public ResultVO<Boolean> checkCollect(HttpServletRequest request, 
                                          @RequestParam Long positionId) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            JobCollect jobCollect = jobCollectMapper.findBySeekerAndPosition(userId, positionId);
            return ResultVO.success("查询成功", jobCollect != null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "查询失败");
        }
    }

    @GetMapping("/list")
    public ResultVO<List<JobPosition>> getCollectList(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            List<JobCollect> collects = jobCollectMapper.findBySeekerId(userId);
            List<Long> positionIds = collects.stream()
                    .map(JobCollect::getPositionId)
                    .collect(Collectors.toList());

            List<JobPosition> jobs = new ArrayList<>();
            if (!positionIds.isEmpty()) {
                jobs = jobPositionMapper.findByIds(positionIds);
            }

            return ResultVO.success("获取收藏列表成功", jobs);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取收藏列表失败");
        }
    }
}
