package com.it_springboot.dto;

import lombok.Data;
import java.io.Serializable;

@Data
public class ResumeMatchResult implements Serializable {
    private Long resumeId;
    private Long jobId;
    private String resumeName;
    private String jobTitle;
    private Double totalScore;
    private Double skillsScore;
    private Double educationScore;
    private Double experienceScore;
    private Double salaryScore;
    private String matchReason;
}