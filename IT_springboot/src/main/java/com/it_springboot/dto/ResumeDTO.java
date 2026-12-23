package com.it_springboot.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ResumeDTO {
    private Long id;
    private Long seekerId;
    private String resumeName;
    private String name;
    private String gender;
    private String phone;
    private String email;
    private String expectedSalary;
    private String workExperienceYears;
    private String education;
    private String major;
    private String schoolName;
    private String majorName;
    private String educationLevel;
    private String enrollmentDate;
    private String graduationDate;
    private String majorCourses;
    private String workCompanyName;
    private String workPositionName;
    private String workEntryDate;
    private String workDepartureDate;
    private String workDescription;
    private String projectName;
    private String projectStartDate;
    private String projectEndDate;
    private String projectDescription;
    private String myResponsibilities;
    private String projectAchievements;
    private String workExperience;
    private String educationExperience;
    private String skills;
    private String projectExperience;
    private String selfEvaluation;
    private BigDecimal expectedSalaryMin;
    private BigDecimal expectedSalaryMax;
    private String attachmentPath;
    private String photoPath;
}
