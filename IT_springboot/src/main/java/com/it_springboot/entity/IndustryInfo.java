package com.it_springboot.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class IndustryInfo implements Serializable {
    private Long id;
    private String industryName;
    private String industryDesc;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
