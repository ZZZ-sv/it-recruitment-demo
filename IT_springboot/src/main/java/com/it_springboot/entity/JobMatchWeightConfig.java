package com.it_springboot.entity;

import lombok.Data;
import java.io.Serializable;

@Data
public class JobMatchWeightConfig implements Serializable {
    private Long id;
    private Long companyId;
    private Long positionId;
    private String featureName;
    private String featureCode;
    private Double weight;
    private Double minWeight;
    private Double maxWeight;
    private String description;
    private String displayName;
    private Integer isEnabled;
    private Integer sortOrder;
    private Integer displayLimit;
    private String createdBy;
}