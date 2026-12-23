package com.it_springboot.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
@Data
public class Admin implements Serializable {
    private Long id;
    private String username;
    private String password;
    private String realName;
    private String role;
    private String avatar;
    private LocalDateTime lastLoginTime;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
