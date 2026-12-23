package com.it_springboot.controller;

import com.it_springboot.entity.Company;
import com.it_springboot.entity.CompanyCollect;
import com.it_springboot.mapper.CompanyCollectMapper;
import com.it_springboot.mapper.CompanyMapper;
import com.it_springboot.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/company-collect")
public class CompanyCollectController {

    @Autowired
    private CompanyCollectMapper companyCollectMapper;

    @Autowired
    private CompanyMapper companyMapper;

    @PostMapping("/add")
    public ResultVO<String> addCollect(HttpServletRequest request, @RequestBody Map<String, Object> requestBody) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            Long companyId = ((Number) requestBody.get("companyId")).longValue();

            if (companyId == null) {
                return ResultVO.error(400, "参数不完整");
            }

            CompanyCollect existingCollect = companyCollectMapper.findBySeekerAndCompany(userId, companyId);
            if (existingCollect != null) {
                return ResultVO.error(400, "已收藏");
            }

            CompanyCollect companyCollect = new CompanyCollect(userId, companyId);
            int rows = companyCollectMapper.insert(companyCollect);
            if (rows > 0) {
                return ResultVO.success("收藏成功", null);
            } else {
                return ResultVO.error(500, "收藏失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "收藏失败");
        }
    }

    @DeleteMapping("/remove")
    public ResultVO<String> removeCollect(HttpServletRequest request, @RequestBody Map<String, Object> requestBody) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            Long companyId = ((Number) requestBody.get("companyId")).longValue();

            if (companyId == null) {
                return ResultVO.error(400, "参数不完整");
            }

            int rows = companyCollectMapper.delete(userId, companyId);
            if (rows > 0) {
                return ResultVO.success("取消收藏成功", null);
            } else {
                return ResultVO.error(404, "收藏不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "取消收藏失败");
        }
    }

    @GetMapping("/check")
    public ResultVO<Boolean> checkCollect(HttpServletRequest request, 
                                          @RequestParam Long companyId) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            CompanyCollect companyCollect = companyCollectMapper.findBySeekerAndCompany(userId, companyId);
            return ResultVO.success("查询成功", companyCollect != null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "查询失败");
        }
    }

    @GetMapping("/list")
    public ResultVO<List<Company>> getCollectList(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            List<CompanyCollect> collects = companyCollectMapper.findBySeekerId(userId);
            List<Long> companyIds = collects.stream()
                    .map(CompanyCollect::getCompanyId)
                    .collect(Collectors.toList());

            List<Company> companies = new ArrayList<>();
            if (!companyIds.isEmpty()) {
                companies = companyMapper.findByIds(companyIds);
            }

            return ResultVO.success("获取收藏列表成功", companies);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取收藏列表失败");
        }
    }
}
