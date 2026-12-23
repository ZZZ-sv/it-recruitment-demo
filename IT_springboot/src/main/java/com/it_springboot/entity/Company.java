package com.it_springboot.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class Company implements Serializable {
    private Long id;
    private String companyName;
    private String username;
    private String password;
    private String industry;
    private String scale;
    private String financingStage;
    private String city;
    private String address;
    private String contactPhone;
    private String contactEmail;
    private String logo;
    private String description;
    private Integer status;
    private Integer auditStatus;
    private Integer pendingAuditStatus;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime lastLoginTime;
}
