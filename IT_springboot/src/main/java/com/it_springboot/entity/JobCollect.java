package com.it_springboot.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class JobCollect implements Serializable {
    private Long id;
    private Long seekerId;
    private Long positionId;
    private LocalDateTime createTime;

    public JobCollect() {
    }

    public JobCollect(Long seekerId, Long positionId) {
        this.seekerId = seekerId;
        this.positionId = positionId;
        this.createTime = LocalDateTime.now();
    }
}
