package com.it_springboot.dto;

import lombok.Data;
import java.io.Serializable;

@Data
public class MatchWeightConfigDTO implements Serializable {
    private Long positionId;
    private Integer skillsWeight;
    private Integer educationWeight;
    private Integer experienceWeight;
    private Integer salaryWeight;
    private Integer displayLimit;
}
