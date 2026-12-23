package com.it_springboot.service.impl;

import com.it_springboot.dto.RegisterDTO;
import com.it_springboot.entity.Admin;
import com.it_springboot.entity.Company;
import com.it_springboot.entity.JobSeeker;
import com.it_springboot.mapper.AdminMapper;
import com.it_springboot.mapper.CompanyMapper;
import com.it_springboot.mapper.JobSeekerMapper;
import com.it_springboot.service.AuthService;
import com.it_springboot.util.PasswordUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Slf4j
public class AuthServiceImpl implements AuthService {

    @Autowired
    private JobSeekerMapper jobSeekerMapper;

    @Autowired
    private CompanyMapper companyMapper;

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private PasswordUtil passwordUtil;

    @Override
    public JobSeeker loginJobSeeker(String username, String password) {
        JobSeeker jobSeeker = jobSeekerMapper.findByUsername(username);
        if (jobSeeker != null && passwordUtil.matches(password, jobSeeker.getPassword())) {
            if (jobSeeker.getStatus() == 1) {
                // 更新最后登录时间
                jobSeeker.setLastLoginTime(LocalDateTime.now());
                jobSeekerMapper.updateLastLoginTime(jobSeeker.getId(), LocalDateTime.now());
                return jobSeeker;
            }
        }
        return null;
    }

    @Override
    @Transactional
    public JobSeeker registerJobSeeker(RegisterDTO registerDTO) {
        // 检查用户名是否已存在
        JobSeeker existing = jobSeekerMapper.findByUsername(registerDTO.getUsername());
        if (existing != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 检查手机号是否已存在
        if (registerDTO.getPhone() != null) {
            JobSeeker existingByPhone = jobSeekerMapper.findByPhone(registerDTO.getPhone());
            if (existingByPhone != null) {
                throw new RuntimeException("手机号已存在");
            }
        }

        // 检查邮箱是否已存在
        if (registerDTO.getEmail() != null) {
            JobSeeker existingByEmail = jobSeekerMapper.findByEmail(registerDTO.getEmail());
            if (existingByEmail != null) {
                throw new RuntimeException("邮箱已存在");
            }
        }

        JobSeeker jobSeeker = new JobSeeker();
        jobSeeker.setUsername(registerDTO.getUsername());
        jobSeeker.setPassword(passwordUtil.encodePassword(registerDTO.getPassword()));
        jobSeeker.setPhone(registerDTO.getPhone());
        jobSeeker.setEmail(registerDTO.getEmail());
        jobSeeker.setRealName(registerDTO.getRealName());
        jobSeeker.setGender(registerDTO.getGender());
        jobSeeker.setStatus(1); // 正常状态
        jobSeeker.setCreateTime(LocalDateTime.now());
        jobSeeker.setUpdateTime(LocalDateTime.now());

        int result = jobSeekerMapper.insert(jobSeeker);
        if (result > 0) {
            return jobSeeker;
        }
        return null;
    }

    @Override
    public Company loginCompany(String username, String password) {
        Company company = companyMapper.findByUsername(username);
        if (company != null && passwordUtil.matches(password, company.getPassword())) {
            if (company.getStatus() == 1) {
                // 更新最后登录时间
                company.setLastLoginTime(LocalDateTime.now());
                companyMapper.updateLastLoginTime(company.getId(), LocalDateTime.now());
                return company;
            }
        }
        return null;
    }

    @Override
    @Transactional
    public Company registerCompany(RegisterDTO registerDTO) {
        // 检查用户名是否已存在
        Company existing = companyMapper.findByUsername(registerDTO.getUsername());
        if (existing != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 检查公司名称是否已存在
        if (registerDTO.getCompanyName() != null) {
            Company existingByName = companyMapper.findByCompanyName(registerDTO.getCompanyName());
            if (existingByName != null) {
                throw new RuntimeException("公司名称已存在");
            }
        }

        Company company = new Company();
        company.setUsername(registerDTO.getUsername());
        company.setPassword(passwordUtil.encodePassword(registerDTO.getPassword()));
        company.setCompanyName(registerDTO.getCompanyName());
        company.setIndustry(registerDTO.getIndustry());
        company.setScale(registerDTO.getScale());
        company.setCity(registerDTO.getCity());
        company.setAddress(registerDTO.getAddress());
        company.setContactPhone(registerDTO.getContactPhone());
        company.setContactEmail(registerDTO.getContactEmail());
        company.setDescription(registerDTO.getDescription());
        company.setStatus(0); // 待审核状态
        company.setAuditStatus(0); // 待审核状态
        company.setCreateTime(LocalDateTime.now());
        company.setUpdateTime(LocalDateTime.now());

        int result = companyMapper.insert(company);
        if (result > 0) {
            return company;
        }
        return null;
    }

    @Override
    public Admin loginAdmin(String username, String password) {
        Admin admin = adminMapper.findByUsername(username);
        if (admin != null && passwordUtil.matches(password, admin.getPassword())) {
            if (admin.getStatus() == 1) {
                // 更新最后登录时间
                admin.setLastLoginTime(LocalDateTime.now());
                adminMapper.updateLastLoginTime(admin.getId(), LocalDateTime.now());
                return admin;
            }
        }
        return null;
    }
}