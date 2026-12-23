package com.it_springboot.recommender;

import com.it_springboot.entity.DeliveryRecord;
import com.it_springboot.entity.JobCollect;
import com.it_springboot.mapper.DeliveryRecordMapper;
import com.it_springboot.mapper.JobCollectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class UserSimilarityCalculator {

    @Autowired
    private JobCollectMapper jobCollectMapper;

    @Autowired
    private DeliveryRecordMapper deliveryRecordMapper;

    private Map<Long, Set<Long>> userInteractionsCache = new HashMap<>();
    private long cacheTimestamp = 0;
    private static final long CACHE_EXPIRY_MS = 5 * 60 * 1000;

    public double calculateSimilarity(Long userId1, Long userId2) {
        if (userId1.equals(userId2)) {
            return 1.0;
        }

        Set<Long> interactions1 = getUserInteractions(userId1);
        Set<Long> interactions2 = getUserInteractions(userId2);

        if (interactions1.isEmpty() || interactions2.isEmpty()) {
            return 0.0;
        }

        return calculateCosineSimilarity(interactions1, interactions2);
    }

    public double calculateCosineSimilarity(Set<Long> set1, Set<Long> set2) {
        Set<Long> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        if (intersection.isEmpty()) {
            return 0.0;
        }

        double dotProduct = intersection.size();
        double magnitude1 = Math.sqrt(set1.size());
        double magnitude2 = Math.sqrt(set2.size());

        if (magnitude1 == 0 || magnitude2 == 0) {
            return 0.0;
        }

        return dotProduct / (magnitude1 * magnitude2);
    }

    public double calculateJaccardSimilarity(Set<Long> set1, Set<Long> set2) {
        Set<Long> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        Set<Long> union = new HashSet<>(set1);
        union.addAll(set2);

        if (union.isEmpty()) {
            return 0.0;
        }

        return (double) intersection.size() / union.size();
    }

    public List<UserSimilarity> findSimilarUsers(Long targetUserId, List<Long> candidateUserIds, int topN) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - cacheTimestamp > CACHE_EXPIRY_MS) {
            refreshCache();
        }

        return candidateUserIds.stream()
                .filter(userId -> !userId.equals(targetUserId))
                .map(userId -> new UserSimilarity(userId, calculateSimilarity(targetUserId, userId)))
                .filter(us -> us.getSimilarity() > 0.1)
                .sorted((u1, u2) -> Double.compare(u2.getSimilarity(), u1.getSimilarity()))
                .limit(topN)
                .collect(Collectors.toList());
    }

    private Set<Long> getUserInteractions(Long userId) {
        if (userInteractionsCache.containsKey(userId)) {
            return userInteractionsCache.get(userId);
        }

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

    private void refreshCache() {
        List<JobCollect> allCollects = jobCollectMapper.findAll();
        List<DeliveryRecord> allDeliveries = deliveryRecordMapper.findAll();

        userInteractionsCache.clear();

        for (JobCollect collect : allCollects) {
            userInteractionsCache.computeIfAbsent(collect.getSeekerId(), k -> new HashSet<>())
                    .add(collect.getPositionId());
        }

        for (DeliveryRecord delivery : allDeliveries) {
            userInteractionsCache.computeIfAbsent(delivery.getSeekerId(), k -> new HashSet<>())
                    .add(delivery.getPositionId());
        }

        cacheTimestamp = System.currentTimeMillis();
    }

    public static class UserSimilarity {
        private Long userId;
        private Double similarity;

        public UserSimilarity(Long userId, Double similarity) {
            this.userId = userId;
            this.similarity = similarity;
        }

        public Long getUserId() {
            return userId;
        }

        public Double getSimilarity() {
            return similarity;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public void setSimilarity(Double similarity) {
            this.similarity = similarity;
        }
    }
}
