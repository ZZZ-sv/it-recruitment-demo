package com.it_springboot.dto;

import lombok.Data;

import java.util.List;

@Data
public class JobDeliveryGroupDTO {
    private Long positionId;
    private String title;
    private String category;
    private String workCity;
    private Integer salaryMin;
    private Integer salaryMax;
    private String salaryUnit;
    private String experienceRequired;
    private String educationRequired;
    private String workType;
    private Integer status;
    private Integer deliveryCount;
    private List<DeliveryRecordDTO> deliveryRecords;
}
