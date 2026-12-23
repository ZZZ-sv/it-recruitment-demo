package com.it_springboot.recommender;

import com.it_springboot.dto.JobRecommendationDTO;
import com.it_springboot.dto.UserProfileDTO;
import com.it_springboot.entity.JobPosition;
import com.it_springboot.mapper.JobCollectMapper;
import com.it_springboot.mapper.DeliveryRecordMapper;
import com.it_springboot.mapper.JobPositionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class HybridRecommender {

    @Autowired
    private ContentBasedRecommender contentBasedRecommender;

    @Autowired
    private UserBasedRecommender userBasedRecommender;

    @Autowired
    private UserProfileAnalyzer userProfileAnalyzer;

    @Autowired
    private JobCollectMapper jobCollectMapper;

    @Autowired
    private DeliveryRecordMapper deliveryRecordMapper;

    @Autowired
    private JobPositionMapper jobPositionMapper;

    private static final double CONTENT_WEIGHT = 0.5;
    private static final double USER_WEIGHT = 0.5;
    private static final double MIN_RECOMMENDATION_SCORE = 0.3;

    public List<JobRecommendationDTO> recommend(Long targetUserId, List<Long> excludedPositionIds, int topN) {
        Set<Long> excludedIds = excludedPositionIds != null ? new HashSet<>(excludedPositionIds) : new HashSet<>();

        UserProfileDTO userProfile = userProfileAnalyzer.analyzeUserProfile(targetUserId);

        if (userProfile.getTotalInteractions() == 0) {
            return getHotJobs(topN);
        }

        List<JobPosition> candidateJobs = jobPositionMapper.findAllJobsWithPagination(0, 100);

        List<JobRecommendationDTO> contentBasedRecs = contentBasedRecommender.recommend(
                userProfile, candidateJobs, new ArrayList<>(excludedIds), topN * 2);

        List<JobRecommendationDTO> userBasedRecs = userBasedRecommender.recommend(
                targetUserId, new ArrayList<>(excludedIds), topN * 2);

        Map<Long, Double> hybridScores = calculateHybridScores(contentBasedRecs, userBasedRecs);

        List<JobRecommendationDTO> recommendations = hybridScores.entrySet().stream()
                .filter(entry -> entry.getValue() >= MIN_RECOMMENDATION_SCORE)
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .limit(topN)
                .map(entry -> {
                    JobPosition job = jobPositionMapper.findById(entry.getKey());
                    if (job == null || job.getStatus() == null || job.getStatus() != 1) {
                        return null;
                    }
                    String reason = generateHybridRecommendationReason(entry.getValue());
                    return JobRecommendationDTO.fromEntity(job, entry.getValue(), reason);
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return recommendations;
    }

    public List<JobRecommendationDTO> recommendByCategory(Long targetUserId, 
                                                          String category,
                                                          List<Long> excludedPositionIds,
                                                          int topN) {
        Set<Long> excludedIds = excludedPositionIds != null ? new HashSet<>(excludedPositionIds) : new HashSet<>();

        UserProfileDTO userProfile = userProfileAnalyzer.analyzeUserProfile(targetUserId);

        if (userProfile.getTotalInteractions() == 0) {
            return getJobsByCategory(category, topN);
        }

        List<JobPosition> candidateJobs = jobPositionMapper.findJobsByCategory(category, 0, 100);

        List<JobRecommendationDTO> contentBasedRecs = contentBasedRecommender.recommend(
                userProfile, candidateJobs, new ArrayList<>(excludedIds), topN * 2);

        List<JobRecommendationDTO> userBasedRecs = userBasedRecommender.recommendByCategory(
                targetUserId, category, new ArrayList<>(excludedIds), topN * 2);

        Map<Long, Double> hybridScores = calculateHybridScores(contentBasedRecs, userBasedRecs);

        List<JobRecommendationDTO> recommendations = hybridScores.entrySet().stream()
                .filter(entry -> entry.getValue() >= MIN_RECOMMENDATION_SCORE)
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .limit(topN)
                .map(entry -> {
                    JobPosition job = jobPositionMapper.findById(entry.getKey());
                    if (job == null || job.getStatus() == null || job.getStatus() != 1) {
                        return null;
                    }
                    if (!category.equals(job.getCategory())) {
                        return null;
                    }
                    String reason = generateHybridRecommendationReason(entry.getValue());
                    return JobRecommendationDTO.fromEntity(job, entry.getValue(), reason);
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return recommendations;
    }

    private Map<Long, Double> calculateHybridScores(List<JobRecommendationDTO> contentBasedRecs,
                                                      List<JobRecommendationDTO> userBasedRecs) {
        Map<Long, Double> hybridScores = new HashMap<>();

        for (JobRecommendationDTO rec : contentBasedRecs) {
            Long positionId = rec.getPositionId();
            Double contentScore = rec.getSimilarityScore();
            Double userScore = 0.0;

            Optional<JobRecommendationDTO> userRec = userBasedRecs.stream()
                    .filter(r -> r.getPositionId().equals(positionId))
                    .findFirst();

            if (userRec.isPresent()) {
                userScore = userRec.get().getSimilarityScore();
            }

            Double hybridScore = contentScore * CONTENT_WEIGHT + userScore * USER_WEIGHT;
            hybridScores.put(positionId, hybridScore);
        }

        for (JobRecommendationDTO rec : userBasedRecs) {
            Long positionId = rec.getPositionId();

            if (!hybridScores.containsKey(positionId)) {
                Double userScore = rec.getSimilarityScore();
                Double hybridScore = userScore * USER_WEIGHT;
                hybridScores.put(positionId, hybridScore);
            }
        }

        return hybridScores;
    }

    private String generateHybridRecommendationReason(double score) {
        if (score >= 1.5) {
            return "智能推荐（综合匹配）";
        } else if (score >= 1.0) {
            return "智能推荐（高度匹配）";
        } else if (score >= 0.7) {
            return "智能推荐（良好匹配）";
        } else if (score >= 0.5) {
            return "智能推荐（一般匹配）";
        } else {
            return "智能推荐";
        }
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
}
