package com.it_springboot.controller;

import com.it_springboot.service.PlatformStatisticsService;
import com.it_springboot.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin
public class PlatformStatisticsController {

    @Autowired
    private PlatformStatisticsService platformStatisticsService;

    /**
     * 获取平台运营核心指标
     * @return 运营指标数据
     */
    @GetMapping("/platform")
    public ResultVO getPlatformStatistics() {
        try {
            var data = platformStatisticsService.getPlatformStatistics();
            return ResultVO.success("获取平台运营指标成功", data);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取平台运营指标失败");
        }
    }

    /**
     * 获取平台活跃度数据
     * @param days 天数
     * @return 活跃度数据
     */
    @GetMapping("/activity")
    public ResultVO getPlatformActivity(@RequestParam(defaultValue = "30") int days) {
        try {
            var data = platformStatisticsService.getPlatformActivity(days);
            return ResultVO.success("获取平台活跃度数据成功", data);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取平台活跃度数据失败");
        }
    }

    /**
     * 获取投递转化率数据
     * @return 转化率数据
     */
    @GetMapping("/conversion")
    public ResultVO getDeliveryConversionRate() {
        try {
            var data = platformStatisticsService.getDeliveryConversionRate();
            return ResultVO.success("获取投递转化率数据成功", data);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取投递转化率数据失败");
        }
    }

    /**
     * 获取企业入驻率数据
     * @return 入驻率数据
     */
    @GetMapping("/entry")
    public ResultVO getCompanyEntryRate() {
        try {
            var data = platformStatisticsService.getCompanyEntryRate();
            return ResultVO.success("获取企业入驻率数据成功", data);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取企业入驻率数据失败");
        }
    }

    /**
     * 获取用户增长趋势
     * @param days 天数
     * @return 增长趋势数据
     */
    @GetMapping("/user-growth")
    public ResultVO getUserGrowthTrend(@RequestParam(defaultValue = "30") int days) {
        try {
            var data = platformStatisticsService.getUserGrowthTrend(days);
            return ResultVO.success("获取用户增长趋势成功", data);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取用户增长趋势失败");
        }
    }

    /**
     * 获取岗位发布趋势
     * @param days 天数
     * @return 发布趋势数据
     */
    @GetMapping("/job-trend")
    public ResultVO getJobPostingTrend(@RequestParam(defaultValue = "30") int days) {
        try {
            var data = platformStatisticsService.getJobPostingTrend(days);
            return ResultVO.success("获取岗位发布趋势成功", data);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取岗位发布趋势失败");
        }
    }
}
