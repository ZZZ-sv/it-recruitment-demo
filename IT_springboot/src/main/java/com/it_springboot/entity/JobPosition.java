package com.it_springboot.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class JobPosition implements Serializable {
    private Long id;
    private Long companyId;
    private String companyName;
    private String companyDescription;
    private String industry;
    private String companySize;
    private String companyAddress;
    private String companyLogo;
    private String title;
    private String category;
    private String description;
    private String requirements;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String salaryUnit;
    private String workCity;
    private String experienceRequired;
    private String educationRequired;
    private String workType;
    private Integer status;
    private Integer viewCount;
    private Integer collectCount;
    private LocalDateTime publishTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
