package com.it_springboot.dto;

import lombok.Data;

import java.util.Map;

@Data
public class UserProfileDTO {
    private Long seekerId;
    
    private String preferredCategory;
    
    private Integer preferredMinSalary;
    
    private Integer preferredMaxSalary;
    
    private String preferredCity;
    
    private String preferredEducation;
    
    private String preferredWorkExperience;
    
    private Map<String, Double> categoryWeights;
    
    private Map<String, Double> cityWeights;
    
    private Map<String, Double> educationWeights;
    
    private Map<String, Integer> experienceWeights;
    
    private Integer totalInteractions;
    
    public void incrementCategoryWeight(String category) {
        categoryWeights.put(category, categoryWeights.getOrDefault(category, 0.0) + 1.0);
        totalInteractions++;
    }
    
    public void incrementCityWeight(String city) {
        cityWeights.put(city, cityWeights.getOrDefault(city, 0.0) + 1.0);
        totalInteractions++;
    }
    
    public void incrementEducationWeight(String education) {
        educationWeights.put(education, educationWeights.getOrDefault(education, 0.0) + 1.0);
        totalInteractions++;
    }
    
    public void incrementExperienceWeight(String experience) {
        String key = experience != null && !experience.isEmpty() ? experience : "0";
        experienceWeights.put(key, experienceWeights.getOrDefault(key, 0) + 1);
        totalInteractions++;
    }
}
