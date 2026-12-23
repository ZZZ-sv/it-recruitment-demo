package com.it_springboot.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CompanyCollect implements Serializable {
    private Long id;
    private Long seekerId;
    private Long companyId;
    private LocalDateTime createTime;

    public CompanyCollect() {
    }

    public CompanyCollect(Long seekerId, Long companyId) {
        this.seekerId = seekerId;
        this.companyId = companyId;
        this.createTime = LocalDateTime.now();
    }
}
