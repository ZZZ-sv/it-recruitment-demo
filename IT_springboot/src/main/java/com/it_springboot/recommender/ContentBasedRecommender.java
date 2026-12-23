package com.it_springboot.recommender;

import com.it_springboot.dto.JobFeatureDTO;
import com.it_springboot.dto.JobRecommendationDTO;
import com.it_springboot.dto.UserProfileDTO;
import com.it_springboot.entity.JobPosition;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class ContentBasedRecommender {

    private static final double CATEGORY_WEIGHT = 0.30;
    private static final double SALARY_WEIGHT = 0.25;
    private static final double CITY_WEIGHT = 0.20;
    private static final double EDUCATION_WEIGHT = 0.15;
    private static final double EXPERIENCE_WEIGHT = 0.10;

    public List<JobRecommendationDTO> recommend(UserProfileDTO userProfile, 
                                                List<JobPosition> candidateJobs,
                                                List<Long> excludedPositionIds,
                                                int topN) {
        if (userProfile.getTotalInteractions() == 0 || candidateJobs.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> excludedIds = excludedPositionIds != null ? new HashSet<>(excludedPositionIds) : new HashSet<>();

        List<JobRecommendationDTO> recommendations = candidateJobs.stream()
                .filter(job -> !excludedIds.contains(job.getId()))
                .map(job -> calculateRecommendation(userProfile, job))
                .filter(rec -> rec.getSimilarityScore() > 0.3)
                .sorted((r1, r2) -> Double.compare(r2.getSimilarityScore(), r1.getSimilarityScore()))
                .limit(topN)
                .collect(Collectors.toList());

        return recommendations;
    }

    private JobRecommendationDTO calculateRecommendation(UserProfileDTO userProfile, JobPosition job) {
        JobFeatureDTO features = new JobFeatureDTO();
        features.setPositionId(job.getId());
        features.setCategory(job.getCategory());
        features.setMinSalary(job.getSalaryMin() != null ? job.getSalaryMin().intValue() : null);
        features.setMaxSalary(job.getSalaryMax() != null ? job.getSalaryMax().intValue() : null);
        features.setCity(job.getWorkCity());
        features.setEducation(job.getEducationRequired());
        features.setWorkExperience(job.getExperienceRequired());

        double categoryScore = features.calculateCategoryMatch(userProfile);
        double salaryScore = features.calculateSalaryMatch(userProfile);
        double cityScore = features.calculateCityMatch(userProfile);
        double educationScore = features.calculateEducationMatch(userProfile);
        double experienceScore = features.calculateExperienceMatch(userProfile);

        double totalScore = categoryScore * CATEGORY_WEIGHT +
                           salaryScore * SALARY_WEIGHT +
                           cityScore * CITY_WEIGHT +
                           educationScore * EDUCATION_WEIGHT +
                           experienceScore * EXPERIENCE_WEIGHT;

        String reason = generateRecommendationReason(categoryScore, salaryScore, cityScore, 
                                                     educationScore, experienceScore, job);

        return JobRecommendationDTO.fromEntity(job, totalScore, reason);
    }

    private String generateRecommendationReason(double categoryScore, double salaryScore, 
                                                 double cityScore, double educationScore,
                                                 double experienceScore, JobPosition job) {
        List<String> reasons = new ArrayList<>();

        if (categoryScore >= 0.8) {
            reasons.add("符合您的职业偏好");
        }
        if (salaryScore >= 0.7) {
            reasons.add("薪资匹配度高");
        }
        if (cityScore >= 0.8) {
            reasons.add("工作地点合适");
        }
        if (educationScore >= 0.8) {
            reasons.add("学历要求匹配");
        }
        if (experienceScore >= 0.7) {
            reasons.add("工作经验符合");
        }

        if (reasons.isEmpty()) {
            return "综合推荐";
        }

        return String.join("，", reasons);
    }

    public List<JobRecommendationDTO> recommendByCategory(UserProfileDTO userProfile,
                                                          List<JobPosition> candidateJobs,
                                                          List<Long> excludedPositionIds,
                                                          int topN) {
        if (userProfile.getPreferredCategory() == null || userProfile.getPreferredCategory().isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> excludedIds = excludedPositionIds != null ? new HashSet<>(excludedPositionIds) : new HashSet<>();

        return candidateJobs.stream()
                .filter(job -> userProfile.getPreferredCategory().equals(job.getCategory()))
                .filter(job -> !excludedIds.contains(job.getId()))
                .map(job -> calculateRecommendation(userProfile, job))
                .sorted((r1, r2) -> Double.compare(r2.getSimilarityScore(), r1.getSimilarityScore()))
                .limit(topN)
                .collect(Collectors.toList());
    }
}
