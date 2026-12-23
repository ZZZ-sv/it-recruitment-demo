package com.it_springboot.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CompanyModification implements Serializable {
    private Long id;
    private Long companyId;
    private String companyName;
    private String industry;
    private String scale;
    private String financingStage;
    private String city;
    private String address;
    private String contactPhone;
    private String contactEmail;
    private String logo;
    private String description;
    private Integer auditStatus;
    private String auditRemark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
