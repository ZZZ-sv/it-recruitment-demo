package com.it_springboot.service;

import com.it_springboot.dto.RegisterDTO;
import com.it_springboot.entity.Admin;
import com.it_springboot.entity.Company;
import com.it_springboot.entity.JobSeeker;

public interface AuthService {
    
    /**
     * 求职者登录
     */
    JobSeeker loginJobSeeker(String username, String password);
    
    /**
     * 求职者注册
     */
    JobSeeker registerJobSeeker(RegisterDTO registerDTO);
    
    /**
     * 企业登录
     */
    Company loginCompany(String username, String password);
    
    /**
     * 企业注册
     */
    Company registerCompany(RegisterDTO registerDTO);
    
    /**
     * 管理员登录
     */
    Admin loginAdmin(String username, String password);
}