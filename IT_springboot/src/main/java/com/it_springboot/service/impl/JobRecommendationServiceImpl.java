package com.it_springboot.service.impl;

import com.it_springboot.dto.JobRecommendationDTO;
import com.it_springboot.dto.UserProfileDTO;
import com.it_springboot.entity.DeliveryRecord;
import com.it_springboot.entity.JobCollect;
import com.it_springboot.entity.JobPosition;
import com.it_springboot.mapper.DeliveryRecordMapper;
import com.it_springboot.mapper.JobCollectMapper;
import com.it_springboot.mapper.JobPositionMapper;
import com.it_springboot.recommender.ContentBasedRecommender;
import com.it_springboot.recommender.UserBasedRecommender;
import com.it_springboot.recommender.UserProfileAnalyzer;
import com.it_springboot.recommender.HybridRecommender;
import com.it_springboot.service.JobRecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class JobRecommendationServiceImpl implements JobRecommendationService {

    @Autowired
    private UserProfileAnalyzer userProfileAnalyzer;

    @Autowired
    private ContentBasedRecommender contentBasedRecommender;

    @Autowired
    private UserBasedRecommender userBasedRecommender;

    @Autowired
    private HybridRecommender hybridRecommender;

    @Autowired
    private JobCollectMapper jobCollectMapper;

    @Autowired
    private DeliveryRecordMapper deliveryRecordMapper;

    @Autowired
    private JobPositionMapper jobPositionMapper;

    @Override
    public List<JobRecommendationDTO> getRecommendations(Long seekerId, int topN) {
        if (seekerId == null) {
            return new ArrayList<>();
        }

        UserProfileDTO userProfile = userProfileAnalyzer.analyzeUserProfile(seekerId);

        if (userProfile.getTotalInteractions() == 0) {
            return getHotJobs(topN);
        }

        Set<Long> excludedPositionIds = getExcludedPositionIds(seekerId);

        List<JobPosition> candidateJobs = jobPositionMapper.findAllJobsWithPagination(0, 100);

        return contentBasedRecommender.recommend(userProfile, candidateJobs, 
                new ArrayList<>(excludedPositionIds), topN);
    }

    @Override
    public List<JobRecommendationDTO> getRecommendationsByCategory(Long seekerId, String category, int topN) {
        if (seekerId == null || category == null || category.isEmpty()) {
            return new ArrayList<>();
        }

        UserProfileDTO userProfile = userProfileAnalyzer.analyzeUserProfile(seekerId);

        if (userProfile.getTotalInteractions() == 0) {
            return getJobsByCategory(category, topN);
        }

        Set<Long> excludedPositionIds = getExcludedPositionIds(seekerId);

        List<JobPosition> candidateJobs = jobPositionMapper.findJobsByCategory(category, 0, 100);

        return contentBasedRecommender.recommend(userProfile, candidateJobs, 
                new ArrayList<>(excludedPositionIds), topN);
    }

    @Override
    public UserProfileDTO getUserProfile(Long seekerId) {
        if (seekerId == null) {
            return new UserProfileDTO();
        }
        return userProfileAnalyzer.analyzeUserProfile(seekerId);
    }

    @Override
    public List<JobRecommendationDTO> refreshRecommendations(Long seekerId, int topN) {
        return getRecommendations(seekerId, topN);
    }

    private Set<Long> getExcludedPositionIds(Long seekerId) {
        Set<Long> excludedIds = new HashSet<>();

        List<JobCollect> collects = jobCollectMapper.findBySeekerId(seekerId);
        excludedIds.addAll(collects.stream()
                .map(JobCollect::getPositionId)
                .collect(Collectors.toList()));

        List<DeliveryRecord> deliveries = deliveryRecordMapper.findBySeekerId(seekerId);
        excludedIds.addAll(deliveries.stream()
                .map(DeliveryRecord::getPositionId)
                .collect(Collectors.toList()));

        return excludedIds;
    }

    private List<JobRecommendationDTO> getHotJobs(int topN) {
        List<JobPosition> hotJobs = jobPositionMapper.findAllJobsWithPagination(0, topN);
        return hotJobs.stream()
                .filter(job -> job.getStatus() != null && job.getStatus() == 1)
                .map(job -> JobRecommendationDTO.fromEntity(job, 0.5, "热门推荐"))
                .collect(Collectors.toList());
    }

    private List<JobRecommendationDTO> getJobsByCategory(String category, int topN) {
        List<JobPosition> jobs = jobPositionMapper.findJobsByCategory(category, 0, topN);
        return jobs.stream()
                .map(job -> JobRecommendationDTO.fromEntity(job, 0.5, "同类推荐"))
                .collect(Collectors.toList());
    }

    @Override
    public List<JobRecommendationDTO> getUserBasedRecommendations(Long seekerId, int topN) {
        if (seekerId == null) {
            return new ArrayList<>();
        }

        Set<Long> excludedPositionIds = getExcludedPositionIds(seekerId);

        List<JobRecommendationDTO> recommendations = userBasedRecommender.recommend(
                seekerId, 
                new ArrayList<>(excludedPositionIds), 
                topN
        );

        if (recommendations.isEmpty()) {
            return getHotJobs(topN);
        }

        return recommendations;
    }

    @Override
    public List<JobRecommendationDTO> getUserBasedRecommendationsByCategory(Long seekerId, String category, int topN) {
        if (seekerId == null || category == null || category.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Long> excludedPositionIds = getExcludedPositionIds(seekerId);

        List<JobRecommendationDTO> recommendations = userBasedRecommender.recommendByCategory(
                seekerId, 
                category,
                new ArrayList<>(excludedPositionIds), 
                topN
        );

        if (recommendations.isEmpty()) {
            return getJobsByCategory(category, topN);
        }

        return recommendations;
    }

    @Override
    public List<JobRecommendationDTO> getHybridRecommendations(Long seekerId, int topN) {
        if (seekerId == null) {
            return new ArrayList<>();
        }

        Set<Long> excludedPositionIds = getExcludedPositionIds(seekerId);

        List<JobRecommendationDTO> recommendations = hybridRecommender.recommend(
                seekerId, 
                new ArrayList<>(excludedPositionIds), 
                topN
        );

        if (recommendations.isEmpty()) {
            return getHotJobs(topN);
        }

        return recommendations;
    }

    @Override
    public List<JobRecommendationDTO> getHybridRecommendationsByCategory(Long seekerId, String category, int topN) {
        if (seekerId == null || category == null || category.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Long> excludedPositionIds = getExcludedPositionIds(seekerId);

        List<JobRecommendationDTO> recommendations = hybridRecommender.recommendByCategory(
                seekerId, 
                category,
                new ArrayList<>(excludedPositionIds), 
                topN
        );

        if (recommendations.isEmpty()) {
            return getJobsByCategory(category, topN);
        }

        return recommendations;
    }
}
