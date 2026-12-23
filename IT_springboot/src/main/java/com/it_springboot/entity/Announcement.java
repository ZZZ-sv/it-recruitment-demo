package com.it_springboot.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class Announcement implements Serializable {
    private Long id;
    private String title;
    private String content;
    private String type;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime publishTime;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}