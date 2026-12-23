package com.it_springboot.dto;

import com.it_springboot.entity.JobPosition;
import lombok.Data;

@Data
public class JobRecommendationDTO {
    private Long positionId;
    
    private String positionName;
    
    private String companyName;
    
    private String category;
    
    private Integer minSalary;
    
    private Integer maxSalary;
    
    private String city;
    
    private String education;
    
    private String workExperience;
    
    private Double similarityScore;
    
    private String recommendReason;
    
    private JobPosition jobPosition;
    
    public static JobRecommendationDTO fromEntity(JobPosition jobPosition, Double similarityScore, String recommendReason) {
        JobRecommendationDTO dto = new JobRecommendationDTO();
        dto.setPositionId(jobPosition.getId());
        dto.setPositionName(jobPosition.getTitle());
        dto.setCompanyName(jobPosition.getCompanyName());
        dto.setCategory(jobPosition.getCategory());
        dto.setMinSalary(jobPosition.getSalaryMin() != null ? jobPosition.getSalaryMin().intValue() : null);
        dto.setMaxSalary(jobPosition.getSalaryMax() != null ? jobPosition.getSalaryMax().intValue() : null);
        dto.setCity(jobPosition.getWorkCity());
        dto.setEducation(jobPosition.getEducationRequired());
        dto.setWorkExperience(jobPosition.getExperienceRequired());
        dto.setSimilarityScore(similarityScore);
        dto.setRecommendReason(recommendReason);
        dto.setJobPosition(jobPosition);
        return dto;
    }
}
