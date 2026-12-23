package com.it_springboot.controller;

import com.it_springboot.mapper.CompanyMapper;
import com.it_springboot.mapper.JobPositionMapper;
import com.it_springboot.mapper.JobSeekerMapper;
import com.it_springboot.mapper.DeliveryRecordMapper;
import com.it_springboot.vo.ResultVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin
public class StatisticsController {

    private static final Logger logger = LoggerFactory.getLogger(StatisticsController.class);

    @Autowired
    private CompanyMapper companyMapper;

    @Autowired
    private JobPositionMapper jobPositionMapper;

    @Autowired
    private JobSeekerMapper jobSeekerMapper;

    @Autowired
    private DeliveryRecordMapper deliveryRecordMapper;

    @GetMapping("/overview")
    public ResultVO<Map<String, Object>> getOverview(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");

            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Map<String, Object> result = new HashMap<>();
            result.put("companyCount", companyMapper.getTotal(null));
            result.put("jobCount", jobPositionMapper.getTotal(null));
            result.put("userCount", jobSeekerMapper.getTotal(null));

            return ResultVO.success("获取统计数据成功", result);
        } catch (Exception e) {
            logger.error("获取统计数据失败: {}", e.getMessage());
            return ResultVO.error(500, "获取统计数据失败");
        }
    }

    @GetMapping("/industry-jobs")
    public ResultVO<List<Map<String, Object>>> getIndustryJobs(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");

            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            List<Map<String, Object>> result = jobPositionMapper.getIndustryJobStats();
            return ResultVO.success("获取行业岗位统计成功", result);
        } catch (Exception e) {
            logger.error("获取行业岗位统计失败: {}", e.getMessage());
            return ResultVO.error(500, "获取行业岗位统计失败");
        }
    }

    @GetMapping("/job-popularity")
    public ResultVO<List<Map<String, Object>>> getJobPopularity(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");

            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            List<Map<String, Object>> result = deliveryRecordMapper.getJobPopularityStats();
            return ResultVO.success("获取岗位投递热度统计成功", result);
        } catch (Exception e) {
            logger.error("获取岗位投递热度统计失败: {}", e.getMessage());
            return ResultVO.error(500, "获取岗位投递热度统计失败");
        }
    }

    @GetMapping("/delivery-trend")
    public ResultVO<List<Map<String, Object>>> getDeliveryTrend(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");

            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            List<Map<String, Object>> result = deliveryRecordMapper.getDeliveryTrend();
            return ResultVO.success("获取投递走势统计成功", result);
        } catch (Exception e) {
            logger.error("获取投递走势统计失败: {}", e.getMessage());
            return ResultVO.error(500, "获取投递走势统计失败");
        }
    }

    @GetMapping("/company-overview")
    public ResultVO<Map<String, Object>> getCompanyOverview(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");
            Long companyId = (Long) request.getAttribute("companyId");

            if (!"company".equals(userType) || companyId == null) {
                return ResultVO.error(403, "权限不足");
            }

            Map<String, Object> result = new HashMap<>();
            result.put("jobCount", jobPositionMapper.getTotal("company_id = " + companyId + " AND status = 1"));
            result.put("deliveryCount", deliveryRecordMapper.getCompanyDeliveryCount(companyId));

            return ResultVO.success("获取企业概览数据成功", result);
        } catch (Exception e) {
            logger.error("获取企业概览数据失败: {}", e.getMessage());
            return ResultVO.error(500, "获取企业概览数据失败");
        }
    }

    @GetMapping("/company-job-popularity")
    public ResultVO<List<Map<String, Object>>> getCompanyJobPopularity(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");
            Long companyId = (Long) request.getAttribute("companyId");

            if (!"company".equals(userType) || companyId == null) {
                return ResultVO.error(403, "权限不足");
            }

            List<Map<String, Object>> result = deliveryRecordMapper.getCompanyJobPopularity(companyId);
            return ResultVO.success("获取企业岗位投递热度统计成功", result);
        } catch (Exception e) {
            logger.error("获取企业岗位投递热度统计失败: {}", e.getMessage());
            return ResultVO.error(500, "获取企业岗位投递热度统计失败");
        }
    }

    @GetMapping("/company-delivery-trend")
    public ResultVO<List<Map<String, Object>>> getCompanyDeliveryTrend(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");
            Long companyId = (Long) request.getAttribute("companyId");

            if (!"company".equals(userType) || companyId == null) {
                return ResultVO.error(403, "权限不足");
            }

            List<Map<String, Object>> result = deliveryRecordMapper.getCompanyDeliveryTrend(companyId);
            return ResultVO.success("获取企业投递走势统计成功", result);
        } catch (Exception e) {
            logger.error("获取企业投递走势统计失败: {}", e.getMessage());
            return ResultVO.error(500, "获取企业投递走势统计失败");
        }
    }

    @GetMapping("/company/recruitment-conversion")
    public ResultVO<List<Map<String, Object>>> getRecruitmentConversion(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");
            Long companyId = (Long) request.getAttribute("companyId");

            if (!"company".equals(userType) || companyId == null) {
                return ResultVO.error(403, "权限不足");
            }

            List<Map<String, Object>> result = deliveryRecordMapper.getRecruitmentConversionRate(companyId);
            return ResultVO.success("获取招聘转化率统计成功", result);
        } catch (Exception e) {
            logger.error("获取招聘转化率统计失败: {}", e.getMessage());
            return ResultVO.error(500, "获取招聘转化率统计失败");
        }
    }

    @GetMapping("/company/interview-pass-rate")
    public ResultVO<Map<String, Object>> getInterviewPassRate(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");
            Long companyId = (Long) request.getAttribute("companyId");

            if (!"company".equals(userType) || companyId == null) {
                return ResultVO.error(403, "权限不足");
            }

            Map<String, Object> result = deliveryRecordMapper.getInterviewPassRate(companyId);
            return ResultVO.success("获取面试通过率统计成功", result);
        } catch (Exception e) {
            logger.error("获取面试通过率统计失败: {}", e.getMessage());
            return ResultVO.error(500, "获取面试通过率统计失败");
        }
    }

    @GetMapping("/company/recruitment-cycle")
    public ResultVO<Map<String, Object>> getRecruitmentCycle(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");
            Long companyId = (Long) request.getAttribute("companyId");

            if (!"company".equals(userType) || companyId == null) {
                return ResultVO.error(403, "权限不足");
            }

            Map<String, Object> result = deliveryRecordMapper.getAverageRecruitmentCycle(companyId);
            return ResultVO.success("获取招聘周期统计成功", result);
        } catch (Exception e) {
            logger.error("获取招聘周期统计失败: {}", e.getMessage());
            return ResultVO.error(500, "获取招聘周期统计失败");
        }
    }

    @GetMapping("/company/resume-match-rate")
    public ResultVO<List<Map<String, Object>>> getResumeMatchRate(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");
            Long companyId = (Long) request.getAttribute("companyId");

            if (!"company".equals(userType) || companyId == null) {
                return ResultVO.error(403, "权限不足");
            }

            List<Map<String, Object>> result = deliveryRecordMapper.getResumeMatchRate(companyId);
            return ResultVO.success("获取简历匹配率统计成功", result);
        } catch (Exception e) {
            logger.error("获取简历匹配率统计失败: {}", e.getMessage());
            return ResultVO.error(500, "获取简历匹配率统计失败");
        }
    }

    @GetMapping("/company/recruitment-funnel")
    public ResultVO<Map<String, Object>> getRecruitmentFunnel(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");
            Long companyId = (Long) request.getAttribute("companyId");

            if (!"company".equals(userType) || companyId == null) {
                return ResultVO.error(403, "权限不足");
            }

            Map<String, Object> result = deliveryRecordMapper.getRecruitmentFunnel(companyId);
            return ResultVO.success("获取招聘漏斗数据成功", result);
        } catch (Exception e) {
            logger.error("获取招聘漏斗数据失败: {}", e.getMessage());
            return ResultVO.error(500, "获取招聘漏斗数据失败");
        }
    }

    @GetMapping("/company/dashboard")
    public ResultVO<Map<String, Object>> getCompanyDashboard(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");
            Long companyId = (Long) request.getAttribute("companyId");

            if (!"company".equals(userType) || companyId == null) {
                return ResultVO.error(403, "权限不足");
            }

            Map<String, Object> dashboard = new HashMap<>();
            dashboard.put("jobCount", jobPositionMapper.getTotal("company_id = " + companyId + " AND status = 1"));
            dashboard.put("deliveryCount", deliveryRecordMapper.getCompanyDeliveryCount(companyId));
            dashboard.put("conversionRate", deliveryRecordMapper.getInterviewPassRate(companyId));
            dashboard.put("recruitmentCycle", deliveryRecordMapper.getAverageRecruitmentCycle(companyId));
            dashboard.put("funnel", deliveryRecordMapper.getRecruitmentFunnel(companyId));

            return ResultVO.success("获取企业数据看板成功", dashboard);
        } catch (Exception e) {
            logger.error("获取企业数据看板失败: {}", e.getMessage());
            return ResultVO.error(500, "获取企业数据看板失败");
        }
    }
}
