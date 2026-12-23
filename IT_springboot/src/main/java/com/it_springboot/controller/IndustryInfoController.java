package com.it_springboot.controller;

import com.it_springboot.entity.IndustryInfo;
import com.it_springboot.entity.PageData;
import com.it_springboot.service.IndustryInfoService;
import com.it_springboot.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/industry")
@CrossOrigin
public class IndustryInfoController {

    @Autowired
    private IndustryInfoService industryInfoService;

    @GetMapping("/list")
    public ResultVO<PageData<IndustryInfo>> getIndustryInfoList(HttpServletRequest request,
                                                     @RequestParam(defaultValue = "1") Integer page,
                                                     @RequestParam(defaultValue = "5") Integer pageSize,
                                                     @RequestParam(required = false) String keyword) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            PageData<IndustryInfo> pageData = industryInfoService.getIndustryInfoList(page, pageSize, keyword);

            return ResultVO.success("获取行业信息列表成功", pageData);
        } catch (Exception e) {
            return ResultVO.error(500, "获取行业信息列表失败");
        }
    }

    @PostMapping
    public ResultVO<String> addIndustryInfo(HttpServletRequest request, @RequestBody IndustryInfo industryInfo) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            if (industryInfo == null || industryInfo.getIndustryName() == null || industryInfo.getIndustryName().isEmpty()) {
                return ResultVO.error(400, "行业名称不能为空");
            }

            boolean success = industryInfoService.addIndustryInfo(industryInfo);
            if (success) {
                return ResultVO.success("新增行业信息成功", null);
            } else {
                return ResultVO.error(500, "行业名称已存在或新增失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "新增行业信息失败");
        }
    }

    @PutMapping
    public ResultVO<String> updateIndustryInfo(HttpServletRequest request, @RequestBody IndustryInfo industryInfo) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            if (industryInfo == null || industryInfo.getId() == null ||
                industryInfo.getIndustryName() == null || industryInfo.getIndustryName().isEmpty()) {
                return ResultVO.error(400, "ID和行业名称不能为空");
            }

            boolean success = industryInfoService.updateIndustryInfo(industryInfo);
            
            if (success) {
                return ResultVO.success("更新行业信息成功", null);
            } else {
                return ResultVO.error(404, "行业信息不存在或行业名称已存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "更新行业信息失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResultVO<String> deleteIndustryInfo(HttpServletRequest request, @PathVariable Long id) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }
            
            if (id == null) {
                return ResultVO.error(400, "ID不能为空");
            }
            
            boolean success = industryInfoService.deleteIndustryInfoById(id);
            if (success) {
                return ResultVO.success("删除行业信息成功", null);
            } else {
                return ResultVO.error(404, "行业信息不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "删除行业信息失败");
        }
    }

    @PostMapping("/batch-delete")
    public ResultVO<String> batchDeleteIndustryInfo(HttpServletRequest request, @RequestBody List<Long> ids) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            if (ids == null || ids.isEmpty()) {
                return ResultVO.error(400, "请选择要删除的行业信息");
            }

            int rows = industryInfoService.batchDeleteIndustryInfo(ids);
            return ResultVO.success("批量删除成功，共删除" + rows + "条记录", null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "批量删除失败");
        }
    }
    
    @GetMapping("/{id}")
    public ResultVO<IndustryInfo> getIndustryInfoById(HttpServletRequest request, @PathVariable Long id) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }
            
            if (id == null) {
                return ResultVO.error(400, "ID不能为空");
            }
            
            IndustryInfo industryInfo = industryInfoService.getIndustryInfoById(id);
            if (industryInfo != null) {
                return ResultVO.success("获取行业信息成功", industryInfo);
            } else {
                return ResultVO.error(404, "行业信息不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取行业信息失败");
        }
    }

    @GetMapping("/all")
    public ResultVO<List<IndustryInfo>> getAllIndustries() {
        try {
            List<IndustryInfo> industries = industryInfoService.getAllIndustries();
            return ResultVO.success("获取所有行业成功", industries);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取所有行业失败");
        }
    }
}
