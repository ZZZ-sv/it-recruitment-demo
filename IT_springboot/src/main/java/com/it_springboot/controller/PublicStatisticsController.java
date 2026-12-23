package com.it_springboot.controller;

import com.it_springboot.mapper.CompanyMapper;
import com.it_springboot.mapper.DeliveryRecordMapper;
import com.it_springboot.mapper.JobPositionMapper;
import com.it_springboot.mapper.JobSeekerMapper;
import com.it_springboot.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 公共统计接口 - 用于前端公开页面展示平台数据
 */
@RestController
@RequestMapping("/api/public/statistics")
@CrossOrigin
public class PublicStatisticsController {

    @Autowired
    private JobPositionMapper jobPositionMapper;

    @Autowired
    private CompanyMapper companyMapper;

    @Autowired
    private JobSeekerMapper jobSeekerMapper;

    @Autowired
    private DeliveryRecordMapper deliveryRecordMapper;

    /**
     * 获取平台公开统计数据
     * 返回：岗位数量、企业数量、用户数量、面试通过率
     */
    @GetMapping
    public ResultVO getPublicStatistics() {
        try {
            Map<String, Object> data = new HashMap<>();
            
            // 岗位数量
            int jobCount = jobPositionMapper.countTotal();
            data.put("jobCount", jobCount);
            
            // 企业数量
            int companyCount = companyMapper.countTotal();
            data.put("companyCount", companyCount);
            
            // 用户数量
            int userCount = jobSeekerMapper.countTotal();
            data.put("userCount", userCount);
            
            // 面试转化率（模拟数据，实际应从投递记录表计算）
            double interviewConversionRate = calculateInterviewConversionRate();
            data.put("interviewConversionRate", interviewConversionRate);
            
            return ResultVO.success("获取统计数据成功", data);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取统计数据失败");
        }
    }

    /**
     * 计算面试转化率
     * 转化率 = 获得面试机会人数 / 投递简历人数 * 100%
     */
    private double calculateInterviewConversionRate() {
        try {
            // 面试转化率 = 获得面试机会人数 / 投递简历人数 * 100%
            // 状态说明：1-待审核, 2-已查看, 3-邀请面试, 4-面试中, 5-已录用, 6-已拒绝
            int totalDeliveries = deliveryRecordMapper.countTotal();
            if (totalDeliveries == 0) {
                return 0;
            }
            // 状态3(邀请面试)、4(面试中)、5(已录用)都视为获得面试机会
            int interviewCount = deliveryRecordMapper.countByStatus(3) + 
                                deliveryRecordMapper.countByStatus(4) + 
                                deliveryRecordMapper.countByStatus(5);
            return (double) interviewCount / totalDeliveries * 100;
        } catch (Exception e) {
            return 0;
        }
    }
}