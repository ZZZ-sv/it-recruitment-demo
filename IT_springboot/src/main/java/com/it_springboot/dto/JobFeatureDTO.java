package com.it_springboot.dto;

import lombok.Data;

@Data
public class JobFeatureDTO {
    private Long positionId;
    
    private String category;
    
    private Integer minSalary;
    
    private Integer maxSalary;
    
    private String city;
    
    private String education;
    
    private String workExperience;
    
    public int parseExperience(String experienceStr) {
        if (experienceStr == null || experienceStr.isEmpty()) {
            return 0;
        }

        String lowerStr = experienceStr.toLowerCase();
        
        if (lowerStr.contains("应届生")) {
            return 0;
        }
        
        if (lowerStr.contains("不限")) {
            return 0;
        }

        try {
            if (lowerStr.contains("以下")) {
                String numStr = experienceStr.replaceAll("[^0-9]", "");
                if (numStr.isEmpty()) {
                    return 0;
                }
                int years = Integer.parseInt(numStr);
                return years - 1;
            }
            
            if (lowerStr.contains("以上")) {
                String numStr = experienceStr.replaceAll("[^0-9]", "");
                if (numStr.isEmpty()) {
                    return 0;
                }
                return Integer.parseInt(numStr);
            }
            
            if (lowerStr.contains("-")) {
                String[] parts = experienceStr.split("-");
                if (parts.length >= 2) {
                    String numStr = parts[1].replaceAll("[^0-9]", "");
                    if (numStr.isEmpty()) {
                        return 0;
                    }
                    return Integer.parseInt(numStr);
                }
            }
            
            String numStr = experienceStr.replaceAll("[^0-9]", "");
            if (numStr.isEmpty()) {
                return 0;
            }
            return Integer.parseInt(numStr);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
    
    public Double calculateSalaryMatch(UserProfileDTO userProfile) {
        if (userProfile.getPreferredMinSalary() == null || userProfile.getPreferredMaxSalary() == null) {
            return 0.5;
        }
        
        int userMin = userProfile.getPreferredMinSalary();
        int userMax = userProfile.getPreferredMaxSalary();
        int jobMin = minSalary != null ? minSalary : 0;
        int jobMax = maxSalary != null ? maxSalary : 0;
        
        if (jobMin == 0 && jobMax == 0) {
            return 0.5;
        }
        
        double overlap = Math.min(userMax, jobMax) - Math.max(userMin, jobMin);
        if (overlap < 0) {
            overlap = 0;
        }
        
        double totalRange = Math.max(userMax, jobMax) - Math.min(userMin, jobMin);
        if (totalRange == 0) {
            return 1.0;
        }
        
        return overlap / totalRange;
    }
    
    public Double calculateCategoryMatch(UserProfileDTO userProfile) {
        if (userProfile.getPreferredCategory() == null || category == null) {
            return 0.5;
        }
        
        return userProfile.getPreferredCategory().equals(category) ? 1.0 : 0.0;
    }
    
    public Double calculateCityMatch(UserProfileDTO userProfile) {
        if (userProfile.getPreferredCity() == null || city == null) {
            return 0.5;
        }
        
        return userProfile.getPreferredCity().equals(city) ? 1.0 : 0.0;
    }
    
    public Double calculateEducationMatch(UserProfileDTO userProfile) {
        if (userProfile.getPreferredEducation() == null || education == null) {
            return 0.5;
        }
        
        return userProfile.getPreferredEducation().equals(education) ? 1.0 : 0.0;
    }
    
    public Double calculateExperienceMatch(UserProfileDTO userProfile) {
            if (userProfile.getPreferredWorkExperience() == null || workExperience == null) {
                return 0.5;
            }
            
            int userExp = parseExperience(userProfile.getPreferredWorkExperience());
            int jobExp = parseExperience(workExperience);
            
            if (userExp == 0 && jobExp == 0) {
                return 1.0;
            }
            
            int diff = Math.abs(userExp - jobExp);
            if (diff == 0) {
                return 1.0;
            } else if (diff == 1) {
                return 0.8;
            } else if (diff == 2) {
                return 0.6;
            } else if (diff == 3) {
                return 0.4;
            } else {
                return 0.2;
            }
        }
}
