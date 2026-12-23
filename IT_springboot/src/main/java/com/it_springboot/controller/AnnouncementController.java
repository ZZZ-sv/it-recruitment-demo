package com.it_springboot.controller;

import com.it_springboot.entity.Announcement;
import com.it_springboot.entity.PageData;
import com.it_springboot.service.AnnouncementService;
import com.it_springboot.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/announcement")
@CrossOrigin
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @GetMapping("/published")
    public ResultVO<List<Announcement>> getPublishedAnnouncements() {
        try {
            List<Announcement> announcements = announcementService.getPublishedAnnouncements();
            return ResultVO.success("获取已发布公告成功", announcements);
        } catch (Exception e) {
            return ResultVO.error(500, "获取已发布公告失败");
        }
    }

    @GetMapping("/list")
    public ResultVO<PageData<Announcement>> getAnnouncementList(HttpServletRequest request,
                                                     @RequestParam(defaultValue = "1") Integer page,
                                                     @RequestParam(defaultValue = "5") Integer pageSize,
                                                     @RequestParam(required = false) String keyword) {
        try {
            // 验证用户类型
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            // 获取分页数据
            PageData<Announcement> pageData = announcementService.getAnnouncementList(page, pageSize, keyword);

            return ResultVO.success("获取公告列表成功", pageData);
        } catch (Exception e) {
            return ResultVO.error(500, "获取公告列表失败");
        }
    }

    @PostMapping
    public ResultVO<String> addAnnouncement(HttpServletRequest request, @RequestBody Announcement announcement) {
        try {
            // 验证用户类型
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            if (announcement == null || announcement.getTitle() == null || announcement.getTitle().isEmpty() ||
                announcement.getContent() == null || announcement.getContent().isEmpty()) {
                return ResultVO.error(400, "标题和内容不能为空");
            }

            boolean success = announcementService.addAnnouncement(announcement);
            if (success) {
                return ResultVO.success("新增公告成功", null);
            } else {
                return ResultVO.error(500, "新增公告失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "新增公告失败");
        }
    }

    @PutMapping
    public ResultVO<String> updateAnnouncement(HttpServletRequest request, @RequestBody Announcement announcement) {
        try {
            // 验证用户类型
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            if (announcement == null || announcement.getId() == null ||
                announcement.getTitle() == null || announcement.getTitle().isEmpty() ||
                announcement.getContent() == null || announcement.getContent().isEmpty()) {
                return ResultVO.error(400, "ID、标题和内容不能为空");
            }

            // 确保publishTime不为null
            if (announcement.getPublishTime() == null) {
                return ResultVO.error(400, "发布时间不能为空");
            }

            boolean success = announcementService.updateAnnouncement(announcement);
            
            if (success) {
                return ResultVO.success("更新公告成功", null);
            } else {
                return ResultVO.error(404, "公告不存在或更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "更新公告失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResultVO<String> deleteAnnouncement(HttpServletRequest request, @PathVariable Long id) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }
            
            if (id == null) {
                return ResultVO.error(400, "ID不能为空");
            }
            
            boolean success = announcementService.deleteAnnouncementById(id);
            if (success) {
                return ResultVO.success("删除公告成功", null);
            } else {
                return ResultVO.error(404, "公告不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "删除公告失败");
        }
    }
    
    @PatchMapping("/status/{id}")
    public ResultVO<String> updateAnnouncementStatus(HttpServletRequest request, @PathVariable Long id, @RequestParam Integer status) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }
            
            if (id == null || status == null) {
                return ResultVO.error(400, "ID和状态不能为空");
            }
            
            boolean success = announcementService.updateAnnouncementStatus(id, status);
            if (success) {
                return ResultVO.success("更新公告状态成功", null);
            } else {
                return ResultVO.error(404, "公告不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "更新公告状态失败");
        }
    }

    @PostMapping("/batch-delete")
    public ResultVO<String> batchDeleteAnnouncement(HttpServletRequest request, @RequestBody List<Long> ids) {
        try {
            // 验证用户类型
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            if (ids == null || ids.isEmpty()) {
                return ResultVO.error(400, "请选择要删除的公告");
            }

            int rows = announcementService.batchDeleteAnnouncement(ids);
            return ResultVO.success("批量删除成功，共删除" + rows + "条记录", null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "批量删除失败");
        }
    }
}