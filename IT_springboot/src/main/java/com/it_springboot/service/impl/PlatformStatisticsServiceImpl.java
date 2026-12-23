package com.it_springboot.service.impl;

import com.it_springboot.mapper.CompanyMapper;
import com.it_springboot.mapper.DeliveryRecordMapper;
import com.it_springboot.mapper.JobPositionMapper;
import com.it_springboot.mapper.JobSeekerMapper;
import com.it_springboot.service.PlatformStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PlatformStatisticsServiceImpl implements PlatformStatisticsService {

    @Autowired
    private JobSeekerMapper jobSeekerMapper;

    @Autowired
    private CompanyMapper companyMapper;

    @Autowired
    private JobPositionMapper jobPositionMapper;

    @Autowired
    private DeliveryRecordMapper deliveryRecordMapper;

    @Override
    public Map<String, Object> getPlatformStatistics() {
        Map<String, Object> result = new HashMap<>();

        // 总用户数
        int totalJobSeekers = jobSeekerMapper.countTotal();
        int totalCompanies = companyMapper.countTotal();
        result.put("totalUsers", totalJobSeekers + totalCompanies);
        result.put("totalJobSeekers", totalJobSeekers);
        result.put("totalCompanies", totalCompanies);

        // 总岗位数
        int totalJobs = jobPositionMapper.countTotal();
        result.put("totalJobs", totalJobs);

        // 总投递数
        int totalDeliveries = deliveryRecordMapper.countTotal();
        result.put("totalDeliveries", totalDeliveries);

        // 今日活跃用户数
        int todayActiveUsers = jobSeekerMapper.countActiveToday() + companyMapper.countActiveToday();
        result.put("todayActiveUsers", todayActiveUsers);

        // 今日新增用户数
        int todayNewUsers = jobSeekerMapper.countNewToday();
        result.put("todayNewUsers", todayNewUsers);

        // 今日新增企业数
        int todayNewCompanies = companyMapper.countNewToday();
        result.put("todayNewCompanies", todayNewCompanies);

        // 今日活跃企业数
        int todayActiveCompanies = companyMapper.countActiveToday();
        result.put("todayActiveCompanies", todayActiveCompanies);

        // 今日新增岗位数
        int todayNewJobs = jobPositionMapper.countNewToday();
        result.put("todayNewJobs", todayNewJobs);

        // 今日投递数
        int todayDeliveries = deliveryRecordMapper.countToday();
        result.put("todayDeliveries", todayDeliveries);

        // 投递转化率
        Map<String, Object> conversionRate = getDeliveryConversionRate();
        result.put("conversionRate", conversionRate);

        // 企业入驻率
        Map<String, Object> entryRate = getCompanyEntryRate();
        result.put("entryRate", entryRate);

        return result;
    }

    @Override
    public Map<String, Object> getPlatformActivity(int days) {
        Map<String, Object> result = new HashMap<>();
        List<String> dates = new ArrayList<>();
        List<Integer> activeUsers = new ArrayList<>();

        LocalDate endDate = LocalDate.now();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = endDate.minusDays(i);
            String dateStr = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            dates.add(dateStr);

            int jobSeekerActive = jobSeekerMapper.countActiveByDate(dateStr);
            int companyActive = companyMapper.countActiveByDate(dateStr);
            activeUsers.add(jobSeekerActive + companyActive);
        }

        result.put("dates", dates);
        result.put("activeUsers", activeUsers);
        return result;
    }

    @Override
    public Map<String, Object> getDeliveryConversionRate() {
        Map<String, Object> result = new HashMap<>();

        int totalDeliveries = deliveryRecordMapper.countTotal();
        int interviewCount = deliveryRecordMapper.countByStatus(2); // 面试中
        int hiredCount = deliveryRecordMapper.countByStatus(3); // 已录用

        double interviewRate = totalDeliveries > 0 ? (double) interviewCount / totalDeliveries * 100 : 0;
        double hireRate = totalDeliveries > 0 ? (double) hiredCount / totalDeliveries * 100 : 0;

        result.put("totalDeliveries", totalDeliveries);
        result.put("interviewCount", interviewCount);
        result.put("hiredCount", hiredCount);
        result.put("interviewRate", interviewRate);
        result.put("hireRate", hireRate);

        return result;
    }

    @Override
    public Map<String, Object> getCompanyEntryRate() {
        Map<String, Object> result = new HashMap<>();

        int totalCompanies = companyMapper.countTotal();
        int approvedCompanies = companyMapper.countApproved();

        double entryRate = totalCompanies > 0 ? (double) approvedCompanies / totalCompanies * 100 : 0;

        result.put("totalCompanies", totalCompanies);
        result.put("approvedCompanies", approvedCompanies);
        result.put("entryRate", entryRate);

        return result;
    }

    @Override
    public Map<String, Object> getUserGrowthTrend(int days) {
        Map<String, Object> result = new HashMap<>();
        List<String> dates = new ArrayList<>();
        List<Integer> newJobSeekers = new ArrayList<>();
        List<Integer> newCompanies = new ArrayList<>();

        LocalDate endDate = LocalDate.now();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = endDate.minusDays(i);
            String dateStr = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            dates.add(dateStr);

            newJobSeekers.add(jobSeekerMapper.countNewByDate(dateStr));
            newCompanies.add(companyMapper.countNewByDate(dateStr));
        }

        result.put("dates", dates);
        result.put("newJobSeekers", newJobSeekers);
        result.put("newCompanies", newCompanies);
        return result;
    }

    @Override
    public Map<String, Object> getJobPostingTrend(int days) {
        Map<String, Object> result = new HashMap<>();
        List<String> dates = new ArrayList<>();
        List<Integer> newJobs = new ArrayList<>();

        LocalDate endDate = LocalDate.now();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = endDate.minusDays(i);
            String dateStr = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            dates.add(dateStr);

            newJobs.add(jobPositionMapper.countNewByDate(dateStr));
        }

        result.put("dates", dates);
        result.put("newJobs", newJobs);
        return result;
    }
}
