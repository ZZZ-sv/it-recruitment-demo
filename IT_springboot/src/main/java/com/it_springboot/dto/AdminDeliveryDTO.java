package com.it_springboot.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AdminDeliveryDTO {
    private Long id;
    private Long companyId;
    private Long positionId;
    private String companyName;
    private String jobTitle;
    private String jobSeekerName;
    private String resume;
    private Integer status;
    private LocalDateTime deliveryTime;
}
