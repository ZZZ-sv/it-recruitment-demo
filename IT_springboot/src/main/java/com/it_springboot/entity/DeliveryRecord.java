package com.it_springboot.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class DeliveryRecord implements Serializable {
    private Long id;
    private Long seekerId;
    private Long positionId;
    private Long resumeId;
    private Integer status;
    private LocalDateTime deliveryTime;
    private LocalDateTime updateTime;
}
