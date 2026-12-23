package com.it_springboot.recommender;

import com.it_springboot.dto.JobRecommendationDTO;
import com.it_springboot.entity.JobCollect;
import com.it_springboot.entity.DeliveryRecord;
import com.it_springboot.entity.JobPosition;
import com.it_springboot.mapper.JobCollectMapper;
import com.it_springboot.mapper.DeliveryRecordMapper;
import com.it_springboot.mapper.JobPositionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class UserBasedRecommender {

    @Autowired
    private UserSimilarityCalculator similarityCalculator;

    @Autowired
    private JobCollectMapper jobCollectMapper;

    @Autowired
    private DeliveryRecordMapper deliveryRecordMapper;

    @Autowired
    private JobPositionMapper jobPositionMapper;

    private static final int MIN_SIMILAR_USERS = 2;
    private static final double MIN_SIMILARITY_THRESHOLD = 0.1;
    private static final double MIN_RECOMMENDATION_SCORE = 0.3;

    public List<JobRecommendationDTO> recommend(Long targetUserId, List<Long> excludedPositionIds, int topN) {
        Set<Long> excludedIds = excludedPositionIds != null ? new HashSet<>(excludedPositionIds) : new HashSet<>();

        Set<Long> targetUserInteractions = getUserInteractions(targetUserId);
        if (targetUserInteractions.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> allUserIds = getAllUserIds();
        allUserIds.remove(targetUserId);

        List<UserSimilarityCalculator.UserSimilarity> similarUsers = 
                similarityCalculator.findSimilarUsers(targetUserId, new ArrayList<>(allUserIds), 20);

        if (similarUsers.size() < MIN_SIMILAR_USERS) {
            return Collections.emptyList();
        }

        Map<Long, Double> jobScores = calculateJobScores(targetUserId, similarUsers, excludedIds);

        List<JobRecommendationDTO> recommendations = jobScores.entrySet().stream()
                .filter(entry -> entry.getValue() >= MIN_RECOMMENDATION_SCORE)
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .limit(topN)
                .map(entry -> {
                    JobPosition job = jobPositionMapper.findById(entry.getKey());
                    if (job == null || job.getStatus() == null || job.getStatus() != 1) {
                        return null;
                    }
                    String reason = generateRecommendationReason(entry.getValue());
                    return JobRecommendationDTO.fromEntity(job, entry.getValue(), reason);
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return recommendations;
    }

    private Map<Long, Double> calculateJobScores(Long targetUserId, 
                                                   List<UserSimilarityCalculator.UserSimilarity> similarUsers,
                                                   Set<Long> excludedIds) {
        Map<Long, Double> jobScores = new HashMap<>();

        Set<Long> targetUserInteractions = getUserInteractions(targetUserId);

        for (UserSimilarityCalculator.UserSimilarity similarUser : similarUsers) {
            if (similarUser.getSimilarity() < MIN_SIMILARITY_THRESHOLD) {
                continue;
            }

            Set<Long> similarUserInteractions = getUserInteractions(similarUser.getUserId());

            for (Long positionId : similarUserInteractions) {
                if (excludedIds.contains(positionId) || targetUserInteractions.contains(positionId)) {
                    continue;
                }

                double currentScore = jobScores.getOrDefault(positionId, 0.0);
                double newScore = currentScore + similarUser.getSimilarity();
                jobScores.put(positionId, newScore);
            }
        }

        return jobScores;
    }

    private String generateRecommendationReason(double score) {
        if (score >= 2.0) {
            return "相似用户强烈推荐";
        } else if (score >= 1.0) {
            return "相似用户推荐";
        } else if (score >= 0.5) {
            return "基于相似用户偏好";
        } else {
            return "用户协同推荐";
        }
    }

    private Set<Long> getUserInteractions(Long userId) {
        Set<Long> interactions = new HashSet<>();

        List<JobCollect> collects = jobCollectMapper.findBySeekerId(userId);
        interactions.addAll(collects.stream()
                .map(JobCollect::getPositionId)
                .collect(Collectors.toList()));

        List<DeliveryRecord> deliveries = deliveryRecordMapper.findBySeekerId(userId);
        interactions.addAll(deliveries.stream()
                .map(DeliveryRecord::getPositionId)
                .collect(Collectors.toList()));

        return interactions;
    }

    private Set<Long> getAllUserIds() {
        Set<Long> userIds = new HashSet<>();

        List<JobCollect> allCollects = jobCollectMapper.findAll();
        userIds.addAll(allCollects.stream()
                .map(JobCollect::getSeekerId)
                .collect(Collectors.toList()));

        List<DeliveryRecord> allDeliveries = deliveryRecordMapper.findAll();
        userIds.addAll(allDeliveries.stream()
                .map(DeliveryRecord::getSeekerId)
                .collect(Collectors.toList()));

        return userIds;
    }

    public List<JobRecommendationDTO> recommendByCategory(Long targetUserId, 
                                                          String category,
                                                          List<Long> excludedPositionIds,
                                                          int topN) {
        Set<Long> excludedIds = excludedPositionIds != null ? new HashSet<>(excludedPositionIds) : new HashSet<>();

        Set<Long> targetUserInteractions = getUserInteractions(targetUserId);
        if (targetUserInteractions.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> allUserIds = getAllUserIds();
        allUserIds.remove(targetUserId);

        List<UserSimilarityCalculator.UserSimilarity> similarUsers = 
                similarityCalculator.findSimilarUsers(targetUserId, new ArrayList<>(allUserIds), 20);

        if (similarUsers.size() < MIN_SIMILAR_USERS) {
            return Collections.emptyList();
        }

        Map<Long, Double> jobScores = calculateJobScoresByCategory(targetUserId, similarUsers, excludedIds, category);

        List<JobRecommendationDTO> recommendations = jobScores.entrySet().stream()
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
                    String reason = generateRecommendationReason(entry.getValue());
                    return JobRecommendationDTO.fromEntity(job, entry.getValue(), reason);
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return recommendations;
    }

    private Map<Long, Double> calculateJobScoresByCategory(Long targetUserId, 
                                                             List<UserSimilarityCalculator.UserSimilarity> similarUsers,
                                                             Set<Long> excludedIds,
                                                             String category) {
        Map<Long, Double> jobScores = new HashMap<>();

        Set<Long> targetUserInteractions = getUserInteractions(targetUserId);

        for (UserSimilarityCalculator.UserSimilarity similarUser : similarUsers) {
            if (similarUser.getSimilarity() < MIN_SIMILARITY_THRESHOLD) {
                continue;
            }

            Set<Long> similarUserInteractions = getUserInteractions(similarUser.getUserId());

            for (Long positionId : similarUserInteractions) {
                if (excludedIds.contains(positionId) || targetUserInteractions.contains(positionId)) {
                    continue;
                }

                JobPosition job = jobPositionMapper.findById(positionId);
                if (job == null || !category.equals(job.getCategory())) {
                    continue;
                }

                double currentScore = jobScores.getOrDefault(positionId, 0.0);
                double newScore = currentScore + similarUser.getSimilarity();
                jobScores.put(positionId, newScore);
            }
        }

        return jobScores;
    }
}
