package com.it_springboot.recommender;

import com.it_springboot.dto.JobFeatureDTO;
import com.it_springboot.dto.UserProfileDTO;
import com.it_springboot.entity.DeliveryRecord;
import com.it_springboot.entity.JobCollect;
import com.it_springboot.entity.JobPosition;
import com.it_springboot.mapper.DeliveryRecordMapper;
import com.it_springboot.mapper.JobCollectMapper;
import com.it_springboot.mapper.JobPositionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class UserProfileAnalyzer {

    @Autowired
    private JobCollectMapper jobCollectMapper;

    @Autowired
    private DeliveryRecordMapper deliveryRecordMapper;

    @Autowired
    private JobPositionMapper jobPositionMapper;

    public UserProfileDTO analyzeUserProfile(Long seekerId) {
        UserProfileDTO profile = new UserProfileDTO();
        profile.setSeekerId(seekerId);
        profile.setCategoryWeights(new HashMap<>());
        profile.setCityWeights(new HashMap<>());
        profile.setEducationWeights(new HashMap<>());
        profile.setExperienceWeights(new HashMap<>());
        profile.setTotalInteractions(0);

        List<JobCollect> collects = jobCollectMapper.findBySeekerId(seekerId);
        List<DeliveryRecord> deliveries = deliveryRecordMapper.findBySeekerId(seekerId);

        Set<Long> positionIds = new HashSet<>();
        positionIds.addAll(collects.stream().map(JobCollect::getPositionId).collect(Collectors.toList()));
        positionIds.addAll(deliveries.stream().map(DeliveryRecord::getPositionId).collect(Collectors.toList()));

        if (positionIds.isEmpty()) {
            return profile;
        }

        List<JobPosition> positions = jobPositionMapper.findByIds(new ArrayList<>(positionIds));

        for (JobPosition position : positions) {
            String category = position.getCategory();
            if (category != null && !category.isEmpty()) {
                profile.incrementCategoryWeight(category);
            }

            String city = position.getWorkCity();
            if (city != null && !city.isEmpty()) {
                profile.incrementCityWeight(city);
            }

            String education = position.getEducationRequired();
            if (education != null && !education.isEmpty()) {
                profile.incrementEducationWeight(education);
            }

            String experience = position.getExperienceRequired();
            if (experience != null && !experience.isEmpty()) {
                profile.incrementExperienceWeight(experience);
            }
        }

        calculatePreferredFeatures(profile, positions);

        return profile;
    }

    private void calculatePreferredFeatures(UserProfileDTO profile, List<JobPosition> positions) {
        if (positions.isEmpty()) {
            return;
        }

        Map.Entry<String, Double> topCategory = profile.getCategoryWeights().entrySet().stream()
                .max(Map.Entry.comparingByValue()).orElse(null);
        if (topCategory != null) {
            profile.setPreferredCategory(topCategory.getKey());
        }

        Map.Entry<String, Double> topCity = profile.getCityWeights().entrySet().stream()
                .max(Map.Entry.comparingByValue()).orElse(null);
        if (topCity != null) {
            profile.setPreferredCity(topCity.getKey());
        }

        Map.Entry<String, Double> topEducation = profile.getEducationWeights().entrySet().stream()
                .max(Map.Entry.comparingByValue()).orElse(null);
        if (topEducation != null) {
            profile.setPreferredEducation(topEducation.getKey());
        }

        Map.Entry<String, Integer> topExperience = profile.getExperienceWeights().entrySet().stream()
                .max(Map.Entry.comparingByValue()).orElse(null);
        if (topExperience != null) {
            profile.setPreferredWorkExperience(topExperience.getKey());
        }

        List<Integer> minSalaries = positions.stream()
                .filter(p -> p.getSalaryMin() != null)
                .map(p -> p.getSalaryMin().intValue())
                .collect(Collectors.toList());
        
        List<Integer> maxSalaries = positions.stream()
                .filter(p -> p.getSalaryMax() != null)
                .map(p -> p.getSalaryMax().intValue())
                .collect(Collectors.toList());

        if (!minSalaries.isEmpty()) {
            double avgMinSalary = minSalaries.stream().mapToInt(Integer::intValue).average().orElse(0);
            profile.setPreferredMinSalary((int) avgMinSalary);
        }

        if (!maxSalaries.isEmpty()) {
            double avgMaxSalary = maxSalaries.stream().mapToInt(Integer::intValue).average().orElse(0);
            profile.setPreferredMaxSalary((int) avgMaxSalary);
        }
    }

    public JobFeatureDTO extractJobFeatures(JobPosition position) {
        JobFeatureDTO features = new JobFeatureDTO();
        features.setPositionId(position.getId());
        features.setCategory(position.getCategory());
        features.setMinSalary(position.getSalaryMin() != null ? position.getSalaryMin().intValue() : null);
        features.setMaxSalary(position.getSalaryMax() != null ? position.getSalaryMax().intValue() : null);
        features.setCity(position.getWorkCity());
        features.setEducation(position.getEducationRequired());
        features.setWorkExperience(position.getExperienceRequired());
        return features;
    }
}
