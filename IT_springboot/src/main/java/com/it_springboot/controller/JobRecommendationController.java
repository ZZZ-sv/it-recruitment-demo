package com.it_springboot.controller;

import com.it_springboot.dto.JobRecommendationDTO;
import com.it_springboot.dto.UserProfileDTO;
import com.it_springboot.service.JobRecommendationService;
import com.it_springboot.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/recommendation")
public class JobRecommendationController {

    @Autowired
    private JobRecommendationService jobRecommendationService;

    @GetMapping("/jobs")
    public ResultVO<List<JobRecommendationDTO>> getRecommendations(HttpServletRequest request,
                                                                     @RequestParam(defaultValue = "10") Integer topN) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long seekerId = (Long) request.getAttribute("userId");
            if (seekerId == null) {
                return ResultVO.error(401, "未登录");
            }

            List<JobRecommendationDTO> recommendations = jobRecommendationService.getRecommendations(seekerId, topN);
            return ResultVO.success("获取推荐职位成功", recommendations);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取推荐职位失败");
        }
    }

    @GetMapping("/jobs/by-category")
    public ResultVO<List<JobRecommendationDTO>> getRecommendationsByCategory(HttpServletRequest request,
                                                                              @RequestParam String category,
                                                                              @RequestParam(defaultValue = "10") Integer topN) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long seekerId = (Long) request.getAttribute("userId");
            if (seekerId == null) {
                return ResultVO.error(401, "未登录");
            }

            List<JobRecommendationDTO> recommendations = jobRecommendationService.getRecommendationsByCategory(seekerId, category, topN);
            return ResultVO.success("获取分类推荐职位成功", recommendations);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取分类推荐职位失败");
        }
    }

    @GetMapping("/profile")
    public ResultVO<UserProfileDTO> getUserProfile(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long seekerId = (Long) request.getAttribute("userId");
            if (seekerId == null) {
                return ResultVO.error(401, "未登录");
            }

            UserProfileDTO userProfile = jobRecommendationService.getUserProfile(seekerId);
            return ResultVO.success("获取用户偏好成功", userProfile);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取用户偏好失败");
        }
    }

    @PostMapping("/refresh")
    public ResultVO<List<JobRecommendationDTO>> refreshRecommendations(HttpServletRequest request,
                                                                         @RequestParam(defaultValue = "10") Integer topN) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long seekerId = (Long) request.getAttribute("userId");
            if (seekerId == null) {
                return ResultVO.error(401, "未登录");
            }

            List<JobRecommendationDTO> recommendations = jobRecommendationService.refreshRecommendations(seekerId, topN);
            return ResultVO.success("刷新推荐职位成功", recommendations);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "刷新推荐职位失败");
        }
    }

    @GetMapping("/user-based/jobs")
    public ResultVO<List<JobRecommendationDTO>> getUserBasedRecommendations(HttpServletRequest request,
                                                                             @RequestParam(defaultValue = "10") Integer topN) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long seekerId = (Long) request.getAttribute("userId");
            if (seekerId == null) {
                return ResultVO.error(401, "未登录");
            }

            List<JobRecommendationDTO> recommendations = jobRecommendationService.getUserBasedRecommendations(seekerId, topN);
            return ResultVO.success("获取基于用户的推荐职位成功", recommendations);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取基于用户的推荐职位失败");
        }
    }

    @GetMapping("/user-based/jobs/by-category")
    public ResultVO<List<JobRecommendationDTO>> getUserBasedRecommendationsByCategory(HttpServletRequest request,
                                                                                      @RequestParam String category,
                                                                                      @RequestParam(defaultValue = "10") Integer topN) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long seekerId = (Long) request.getAttribute("userId");
            if (seekerId == null) {
                return ResultVO.error(401, "未登录");
            }

            List<JobRecommendationDTO> recommendations = jobRecommendationService.getUserBasedRecommendationsByCategory(seekerId, category, topN);
            return ResultVO.success("获取基于用户的分类推荐职位成功", recommendations);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取基于用户的分类推荐职位失败");
        }
    }

    @GetMapping("/hybrid/jobs")
    public ResultVO<List<JobRecommendationDTO>> getHybridRecommendations(HttpServletRequest request,
                                                                             @RequestParam(defaultValue = "10") Integer topN) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long seekerId = (Long) request.getAttribute("userId");
            if (seekerId == null) {
                return ResultVO.error(401, "未登录");
            }

            List<JobRecommendationDTO> recommendations = jobRecommendationService.getHybridRecommendations(seekerId, topN);
            return ResultVO.success("获取混合推荐职位成功", recommendations);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取混合推荐职位失败");
        }
    }

    @GetMapping("/hybrid/jobs/by-category")
    public ResultVO<List<JobRecommendationDTO>> getHybridRecommendationsByCategory(HttpServletRequest request,
                                                                                      @RequestParam String category,
                                                                                      @RequestParam(defaultValue = "10") Integer topN) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long seekerId = (Long) request.getAttribute("userId");
            if (seekerId == null) {
                return ResultVO.error(401, "未登录");
            }

            List<JobRecommendationDTO> recommendations = jobRecommendationService.getHybridRecommendationsByCategory(seekerId, category, topN);
            return ResultVO.success("获取混合分类推荐职位成功", recommendations);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取混合分类推荐职位失败");
        }
    }
}
