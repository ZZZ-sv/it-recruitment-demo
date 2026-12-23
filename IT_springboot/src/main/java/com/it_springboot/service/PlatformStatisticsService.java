package com.it_springboot.service;

import java.util.Map;

public interface PlatformStatisticsService {
    /**
     * 获取平台运营核心指标
     * @return 运营指标数据
     */
    Map<String, Object> getPlatformStatistics();

    /**
     * 获取平台活跃度数据（按天）
     * @param days 天数
     * @return 活跃度数据
     */
    Map<String, Object> getPlatformActivity(int days);

    /**
     * 获取投递转化率数据
     * @return 转化率数据
     */
    Map<String, Object> getDeliveryConversionRate();

    /**
     * 获取企业入驻率数据
     * @return 入驻率数据
     */
    Map<String, Object> getCompanyEntryRate();

    /**
     * 获取用户增长趋势
     * @param days 天数
     * @return 增长趋势数据
     */
    Map<String, Object> getUserGrowthTrend(int days);

    /**
     * 获取岗位发布趋势
     * @param days 天数
     * @return 发布趋势数据
     */
    Map<String, Object> getJobPostingTrend(int days);
}
