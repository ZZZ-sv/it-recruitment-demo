package com.it_springboot.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class JobSeeker implements Serializable {
    private Long id;
    private String username;
    private String password;
    private String phone;
    private String email;
    private String realName;
    private Integer gender;
    private String avatar;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime lastLoginTime;
}
