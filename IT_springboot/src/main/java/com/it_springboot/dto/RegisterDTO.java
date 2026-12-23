package com.it_springboot.dto;

import lombok.Data;

@Data
public class RegisterDTO {
    private String username;
    private String password;
    private String phone;
    private String email;
    private String realName;
    private Integer gender;
    private String companyName;
    private String industry;
    private String scale;
    private String city;
    private String address;
    private String contactPhone;
    private String contactEmail;
    private String description;
    private String userType; // jobseeker, company, admin
}