package com.it_springboot.controller;

import com.it_springboot.dto.ResumeDTO;
import com.it_springboot.entity.Resume;
import com.it_springboot.mapper.DeliveryRecordMapper;
import com.it_springboot.service.ResumeService;
import com.it_springboot.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/resume")
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private DeliveryRecordMapper deliveryRecordMapper;

    @PostMapping("/create")
    public ResultVO<String> createResume(HttpServletRequest request, @RequestBody ResumeDTO resumeDTO) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            if (resumeDTO == null) {
                return ResultVO.error(400, "简历信息不能为空");
            }
            if (resumeDTO.getResumeName() == null || resumeDTO.getResumeName().isEmpty()) {
                return ResultVO.error(400, "简历名称不能为空");
            }

            resumeDTO.setSeekerId(userId);

            boolean success = resumeService.createResume(resumeDTO);
            if (success) {
                return ResultVO.success("创建简历成功", null);
            } else {
                return ResultVO.error(500, "创建简历失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "创建简历失败");
        }
    }

    @PutMapping("/update")
    public ResultVO<String> updateResume(HttpServletRequest request, @RequestBody ResumeDTO resumeDTO) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            if (resumeDTO == null || resumeDTO.getId() == null) {
                return ResultVO.error(400, "简历信息不能为空");
            }

            Resume existingResume = resumeService.getResumeById(resumeDTO.getId());
            if (existingResume == null) {
                return ResultVO.error(404, "简历不存在");
            }

            if (!existingResume.getSeekerId().equals(userId)) {
                return ResultVO.error(403, "无权修改此简历");
            }

            resumeDTO.setSeekerId(userId);

            boolean success = resumeService.updateResume(resumeDTO);
            if (success) {
                return ResultVO.success("更新简历成功", null);
            } else {
                return ResultVO.error(500, "更新简历失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "更新简历失败");
        }
    }

    @GetMapping("/list")
    public ResultVO<List<Resume>> getResumeList(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            List<Resume> resumes = resumeService.getResumesBySeekerId(userId);
            return ResultVO.success("获取简历列表成功", resumes);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取简历列表失败");
        }
    }

    @GetMapping("/{id}")
    public ResultVO<Resume> getResumeById(HttpServletRequest request, @PathVariable Long id) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            if (id == null) {
                return ResultVO.error(400, "简历ID不能为空");
            }

            Resume resume = resumeService.getResumeById(id);
            if (resume == null) {
                return ResultVO.error(404, "简历不存在");
            }

            if (!resume.getSeekerId().equals(userId)) {
                return ResultVO.error(403, "无权查看此简历");
            }

            return ResultVO.success("获取简历成功", resume);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取简历失败");
        }
    }

    @DeleteMapping("/{id}")
    public ResultVO<String> deleteResume(HttpServletRequest request, @PathVariable Long id) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            if (id == null) {
                return ResultVO.error(400, "简历ID不能为空");
            }

            Resume resume = resumeService.getResumeById(id);
            if (resume == null) {
                return ResultVO.error(404, "简历不存在");
            }

            if (!resume.getSeekerId().equals(userId)) {
                return ResultVO.error(403, "无权删除此简历");
            }

            boolean success = resumeService.deleteResume(id);
            if (success) {
                return ResultVO.success("删除简历成功", null);
            } else {
                return ResultVO.error(500, "删除简历失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "删除简历失败");
        }
    }

    @PostMapping("/set-default/{id}")
    public ResultVO<String> setDefaultResume(HttpServletRequest request, @PathVariable Long id) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            if (id == null) {
                return ResultVO.error(400, "简历ID不能为空");
            }

            Resume resume = resumeService.getResumeById(id);
            if (resume == null) {
                return ResultVO.error(404, "简历不存在");
            }

            if (!resume.getSeekerId().equals(userId)) {
                return ResultVO.error(403, "无权设置此简历");
            }

            boolean success = resumeService.setDefaultResume(userId, id);
            if (success) {
                return ResultVO.success("设置默认简历成功", null);
            } else {
                return ResultVO.error(500, "设置默认简历失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "设置默认简历失败");
        }
    }

    @PostMapping("/cancel-default/{id}")
    public ResultVO<String> cancelDefaultResume(HttpServletRequest request, @PathVariable Long id) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            if (id == null) {
                return ResultVO.error(400, "简历ID不能为空");
            }

            Resume resume = resumeService.getResumeById(id);
            if (resume == null) {
                return ResultVO.error(404, "简历不存在");
            }

            if (!resume.getSeekerId().equals(userId)) {
                return ResultVO.error(403, "无权取消此简历的默认状态");
            }

            boolean success = resumeService.cancelDefaultResume(id);
            if (success) {
                return ResultVO.success("取消默认简历成功", null);
            } else {
                return ResultVO.error(500, "取消默认简历失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "取消默认简历失败");
        }
    }

    @GetMapping("/default")
    public ResultVO<Resume> getDefaultResume(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            Resume resume = resumeService.getDefaultResume(userId);
            if (resume == null) {
                return ResultVO.error(404, "未找到默认简历");
            }

            return ResultVO.success("获取默认简历成功", resume);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取默认简历失败");
        }
    }

    @GetMapping("/company-view/{id}")
    public ResultVO<Resume> getResumeForCompanyView(HttpServletRequest request, @PathVariable Long id) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"company".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long companyId = (Long) request.getAttribute("companyId");
            if (companyId == null) {
                return ResultVO.error(401, "未登录");
            }

            if (id == null) {
                return ResultVO.error(400, "简历ID不能为空");
            }

            Resume resume = resumeService.getResumeById(id);
            if (resume == null) {
                return ResultVO.error(404, "简历不存在");
            }

            boolean isDeliveredToCompany = deliveryRecordMapper.checkResumeDeliveredToCompany(id, companyId);
            if (!isDeliveredToCompany) {
                return ResultVO.error(403, "无权查看此简历");
            }

            return ResultVO.success("获取简历成功", resume);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取简历失败");
        }
    }

    @GetMapping("/admin-view/{deliveryId}")
    public ResultVO<Resume> getResumeForAdminView(HttpServletRequest request, @PathVariable Long deliveryId) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            if (deliveryId == null) {
                return ResultVO.error(400, "投递记录ID不能为空");
            }

            Long resumeId = deliveryRecordMapper.getResumeIdByDeliveryId(deliveryId);
            if (resumeId == null) {
                return ResultVO.error(404, "未找到对应的简历");
            }

            Resume resume = resumeService.getResumeById(resumeId);
            if (resume == null) {
                return ResultVO.error(404, "简历不存在");
            }

            return ResultVO.success("获取简历成功", resume);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取简历失败");
        }
    }
}