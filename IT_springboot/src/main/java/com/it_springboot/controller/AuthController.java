package com.it_springboot.controller;

import com.it_springboot.dto.LoginDTO;
import com.it_springboot.dto.RegisterDTO;
import com.it_springboot.entity.Admin;
import com.it_springboot.entity.Company;
import com.it_springboot.entity.JobSeeker;
import com.it_springboot.entity.SystemLog;
import com.it_springboot.service.AuthService;
import com.it_springboot.service.SystemLogService;
import com.it_springboot.util.JwtUtil;
import com.it_springboot.vo.ResultVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Slf4j
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private SystemLogService systemLogService;

    /**
     * 求职者登录
     */
    @PostMapping("/jobseeker/login")
    public ResultVO loginJobSeeker(@RequestBody LoginDTO loginDTO, HttpServletRequest request) {
        try {
            JobSeeker jobSeeker = authService.loginJobSeeker(loginDTO.getUsername(), loginDTO.getPassword());
            if (jobSeeker != null) {
                String token = jwtUtil.generateToken(jobSeeker.getId(), "jobseeker");
                Map<String, Object> data = new HashMap<>();
                data.put("token", token);
                data.put("userInfo", jobSeeker);
                
                // 记录登录成功日志
                SystemLog log = new SystemLog();
                log.setAction("求职者登录");
                log.setContent("求职者 " + jobSeeker.getUsername() + " 登录成功");
                log.setOperator(jobSeeker.getUsername());
                log.setIp(request.getRemoteAddr());
                log.setType("operation");
                systemLogService.recordLog(log);
                
                return ResultVO.success("登录成功", data);
            }
            
            // 记录登录失败日志
            SystemLog log = new SystemLog();
            log.setAction("求职者登录");
            log.setContent("求职者 " + loginDTO.getUsername() + " 登录失败：用户名或密码错误");
            log.setOperator(loginDTO.getUsername());
            log.setIp(request.getRemoteAddr());
            log.setType("operation");
            systemLogService.recordLog(log);
            
            return ResultVO.error("用户名或密码错误");
        } catch (Exception e) {
            log.error("求职者登录失败: {}", e.getMessage());
            
            // 记录登录异常日志
            SystemLog log = new SystemLog();
            log.setAction("求职者登录");
            log.setContent("求职者 " + loginDTO.getUsername() + " 登录异常：" + e.getMessage());
            log.setOperator(loginDTO.getUsername());
            log.setIp(request.getRemoteAddr());
            log.setType("error");
            systemLogService.recordLog(log);
            
            return ResultVO.error("登录失败");
        }
    }

    /**
     * 求职者注册
     */
    @PostMapping("/jobseeker/register")
    public ResultVO registerJobSeeker(@RequestBody RegisterDTO registerDTO) {
        try {
            JobSeeker jobSeeker = authService.registerJobSeeker(registerDTO);
            if (jobSeeker != null) {
                return ResultVO.success("注册成功");
            }
            return ResultVO.error("注册失败");
        } catch (Exception e) {
            log.error("求职者注册失败: {}", e.getMessage());
            return ResultVO.error("注册失败: " + e.getMessage());
        }
    }

    /**
     * 企业登录
     */
    @PostMapping("/company/login")
    public ResultVO loginCompany(@RequestBody LoginDTO loginDTO, HttpServletRequest request) {
        try {
            Company company = authService.loginCompany(loginDTO.getUsername(), loginDTO.getPassword());
            if (company != null) {
                String token = jwtUtil.generateToken(company.getId(), "company");
                Map<String, Object> data = new HashMap<>();
                data.put("token", token);
                data.put("userInfo", company);
                
                // 记录登录成功日志
                SystemLog log = new SystemLog();
                log.setAction("企业登录");
                log.setContent("企业 " + company.getUsername() + " 登录成功");
                log.setOperator(company.getUsername());
                log.setIp(request.getRemoteAddr());
                log.setType("operation");
                systemLogService.recordLog(log);
                
                return ResultVO.success("登录成功", data);
            }
            
            // 记录登录失败日志
            SystemLog log = new SystemLog();
            log.setAction("企业登录");
            log.setContent("企业 " + loginDTO.getUsername() + " 登录失败：用户名或密码错误");
            log.setOperator(loginDTO.getUsername());
            log.setIp(request.getRemoteAddr());
            log.setType("operation");
            systemLogService.recordLog(log);
            
            return ResultVO.error("用户名或密码错误");
        } catch (Exception e) {
            log.error("企业登录失败: {}", e.getMessage());
            
            // 记录登录异常日志
            SystemLog log = new SystemLog();
            log.setAction("企业登录");
            log.setContent("企业 " + loginDTO.getUsername() + " 登录异常：" + e.getMessage());
            log.setOperator(loginDTO.getUsername());
            log.setIp(request.getRemoteAddr());
            log.setType("error");
            systemLogService.recordLog(log);
            
            return ResultVO.error("登录失败");
        }
    }

    /**
     * 企业注册
     */
    @PostMapping("/company/register")
    public ResultVO registerCompany(@RequestBody RegisterDTO registerDTO) {
        try {
            Company company = authService.registerCompany(registerDTO);
            if (company != null) {
                return ResultVO.success("注册成功");
            }
            return ResultVO.error("注册失败");
        } catch (Exception e) {
            log.error("企业注册失败: {}", e.getMessage());
            return ResultVO.error("注册失败: " + e.getMessage());
        }
    }

    /**
     * 管理员登录
     */
    @PostMapping("/admin/login")
    public ResultVO loginAdmin(@RequestBody LoginDTO loginDTO, HttpServletRequest request) {
        try {
            Admin admin = authService.loginAdmin(loginDTO.getUsername(), loginDTO.getPassword());
            if (admin != null) {
                String token = jwtUtil.generateToken(admin.getId(), "admin");
                Map<String, Object> data = new HashMap<>();
                data.put("token", token);
                data.put("userInfo", admin);
                
                // 记录登录成功日志
                SystemLog log = new SystemLog();
                log.setAction("管理员登录");
                log.setContent("管理员 " + admin.getUsername() + " 登录成功");
                log.setOperator(admin.getUsername());
                log.setIp(request.getRemoteAddr());
                log.setType("operation");
                systemLogService.recordLog(log);
                
                return ResultVO.success("登录成功", data);
            }
            
            // 记录登录失败日志
            SystemLog log = new SystemLog();
            log.setAction("管理员登录");
            log.setContent("管理员 " + loginDTO.getUsername() + " 登录失败：用户名或密码错误");
            log.setOperator(loginDTO.getUsername());
            log.setIp(request.getRemoteAddr());
            log.setType("operation");
            systemLogService.recordLog(log);
            
            return ResultVO.error("用户名或密码错误");
        } catch (Exception e) {
            log.error("管理员登录失败: {}", e.getMessage());
            
            // 记录登录异常日志
            SystemLog log = new SystemLog();
            log.setAction("管理员登录");
            log.setContent("管理员 " + loginDTO.getUsername() + " 登录异常：" + e.getMessage());
            log.setOperator(loginDTO.getUsername());
            log.setIp(request.getRemoteAddr());
            log.setType("error");
            systemLogService.recordLog(log);
            
            return ResultVO.error("登录失败");
        }
    }
}