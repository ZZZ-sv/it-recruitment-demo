package com.it_springboot.controller;

import com.it_springboot.entity.Admin;
import com.it_springboot.entity.SystemLog;
import com.it_springboot.mapper.AdminMapper;
import com.it_springboot.service.SystemLogService;
import com.it_springboot.util.PasswordUtil;
import com.it_springboot.vo.ResultVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private AdminMapper adminMapper;
    
    @Autowired
    private PasswordUtil passwordUtil;

    @Autowired
    private SystemLogService systemLogService;

    /**
     * 获取当前登录管理员信息
     */
    @GetMapping("/current")
    public ResultVO<Admin> getCurrentAdmin(HttpServletRequest request) {
        try {
            // 从请求属性中获取管理员ID（由拦截器设置）
            Long adminId = (Long) request.getAttribute("userId");
            String userType = (String) request.getAttribute("userType");

            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Admin admin = adminMapper.findById(adminId);
            if (admin != null) {
                return ResultVO.success("获取管理员信息成功", admin);
            } else {
                return ResultVO.error(404, "管理员不存在");
            }
        } catch (Exception e) {
            logger.error("获取管理员信息失败: {}", e.getMessage());
            return ResultVO.error(500, "获取管理员信息失败");
        }
    }

    /**
     * 获取管理员列表（支持分页和搜索）
     */
    @GetMapping("/list")
    public ResultVO<Map<String, Object>> getAdminList(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "5") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "username") String searchType) {
        try {
            String userType = (String) request.getAttribute("userType");

            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            // 计算偏移量
            int offset = (page - 1) * pageSize;

            // 获取管理员列表
            List<Admin> adminList = adminMapper.findWithPagination(offset, pageSize, keyword, searchType);

            // 获取总记录数
            int total = adminMapper.countWithPagination(keyword, searchType);

            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("list", adminList);
            result.put("total", total);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("pages", (int) Math.ceil((double) total / pageSize));

            return ResultVO.success("获取管理员列表成功", result);
        } catch (Exception e) {
            logger.error("获取管理员列表失败: {}", e.getMessage());
            return ResultVO.error(500, "获取管理员列表失败");
        }
    }

    /**
     * 批量删除管理员
     */
    @PostMapping("/batch-delete")
    public ResultVO<String> batchDeleteAdmins(HttpServletRequest request, @RequestBody List<Long> adminIds) {
        try {
            String userType = (String) request.getAttribute("userType");
            Long currentAdminId = (Long) request.getAttribute("userId");

            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            if (adminIds == null || adminIds.isEmpty()) {
                return ResultVO.error(400, "请选择要删除的管理员");
            }

            // 调用批量删除方法
            int deletedCount = adminMapper.batchDelete(adminIds);
            
            // 记录删除日志
            Admin currentAdmin = adminMapper.findById(currentAdminId);
            String operator = currentAdmin != null ? currentAdmin.getUsername() : "未知管理员";
            
            SystemLog log = new SystemLog();
            log.setAction("批量删除管理员");
            log.setContent("管理员 " + operator + " 批量删除了 " + deletedCount + " 个管理员，ID列表：" + adminIds.toString());
            log.setOperator(operator);
            log.setIp(request.getRemoteAddr());
            log.setType("operation");
            systemLogService.recordLog(log);

            return ResultVO.success("批量删除成功，共删除" + deletedCount + "个管理员");
        } catch (Exception e) {
            logger.error("批量删除管理员失败: {}", e.getMessage());
            
            // 记录删除异常日志
            Long currentAdminId = (Long) request.getAttribute("userId");
            Admin currentAdmin = adminMapper.findById(currentAdminId);
            String operator = currentAdmin != null ? currentAdmin.getUsername() : "未知管理员";
            
            SystemLog log = new SystemLog();
            log.setAction("批量删除管理员");
            log.setContent("管理员 " + operator + " 批量删除管理员异常：" + e.getMessage());
            log.setOperator(operator);
            log.setIp(request.getRemoteAddr());
            log.setType("error");
            systemLogService.recordLog(log);
            
            return ResultVO.error(500, "批量删除管理员失败");
        }
    }
    
    /**
     * 根据ID删除单个管理员
     */
    @DeleteMapping("/{id}")
    public ResultVO<String> deleteAdminById(HttpServletRequest request, @PathVariable Long id) {
        try {
            String userType = (String) request.getAttribute("userType");

            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            if (id == null) {
                return ResultVO.error(400, "管理员ID不能为空");
            }

            // 调用单个删除方法
            int deletedCount = adminMapper.deleteById(id);

            if (deletedCount > 0) {
                return ResultVO.success("删除管理员成功");
            } else {
                return ResultVO.error(404, "管理员不存在或已被删除");
            }
        } catch (Exception e) {
            logger.error("删除管理员失败: {}", e.getMessage());
            return ResultVO.error(500, "删除管理员失败");
        }
    }
    
    /**
     * 重置管理员密码
     */
    @PostMapping("/reset-password/{id}")
    public ResultVO<String> resetPassword(HttpServletRequest request, @PathVariable Long id) {
        try {
            String userType = (String) request.getAttribute("userType");

            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            if (id == null) {
                return ResultVO.error(400, "管理员ID不能为空");
            }
            
            // 默认密码"123456"加密处理
            String defaultPassword = passwordUtil.encodePassword("123456");
            
            // 调用重置密码方法
            int rows = adminMapper.resetPassword(id, defaultPassword);
            
            if (rows > 0) {
                return ResultVO.success("密码重置成功，默认密码：123456");
            } else {
                return ResultVO.error(404, "管理员不存在");
            }
        } catch (Exception e) {
            logger.error("重置密码失败: {}", e.getMessage());
            return ResultVO.error(500, "重置密码失败");
        }
    }
    
    /**
     * 修改当前管理员密码
     */
    @PostMapping("/change-password")
    public ResultVO<String> changePassword(HttpServletRequest request, @RequestBody Map<String, String> passwordData) {
        try {
            String userType = (String) request.getAttribute("userType");
            Long adminId = (Long) request.getAttribute("userId");

            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            String oldPassword = passwordData.get("oldPassword");
            String newPassword = passwordData.get("newPassword");
            String confirmPassword = passwordData.get("confirmPassword");

            // 验证参数
            if (oldPassword == null || oldPassword.isEmpty()) {
                return ResultVO.error(400, "请输入当前密码");
            }
            if (newPassword == null || newPassword.isEmpty()) {
                return ResultVO.error(400, "请输入新密码");
            }
            if (confirmPassword == null || confirmPassword.isEmpty()) {
                return ResultVO.error(400, "请确认新密码");
            }
            if (!newPassword.equals(confirmPassword)) {
                return ResultVO.error(400, "两次输入的新密码不一致");
            }

            // 获取当前管理员信息
            Admin admin = adminMapper.findById(adminId);
            if (admin == null) {
                return ResultVO.error(404, "管理员不存在");
            }

            // 验证当前密码是否正确
            if (!passwordUtil.matches(oldPassword, admin.getPassword())) {
                return ResultVO.error(400, "当前密码输入错误");
            }

            // 加密新密码并更新
            String encodedNewPassword = passwordUtil.encodePassword(newPassword);
            int rows = adminMapper.updatePassword(adminId, encodedNewPassword);

            if (rows > 0) {
                return ResultVO.success("密码修改成功");
            } else {
                return ResultVO.error(500, "密码修改失败");
            }
        } catch (Exception e) {
            logger.error("修改密码失败: {}", e.getMessage());
            return ResultVO.error(500, "修改密码失败");
        }
    }

    /**
     * 更新管理员头像
     */
    @PostMapping("/update-avatar")
    public ResultVO<String> updateAvatar(HttpServletRequest request, @RequestBody Map<String, String> avatarData) {
        try {
            String userType = (String) request.getAttribute("userType");
            Long adminId = (Long) request.getAttribute("userId");

            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            String avatar = avatarData.get("avatar");
            if (avatar == null || avatar.isEmpty()) {
                return ResultVO.error(400, "头像URL不能为空");
            }

            int rows = adminMapper.updateAvatar(adminId, avatar);
            if (rows > 0) {
                return ResultVO.success("头像更新成功");
            } else {
                return ResultVO.error(500, "头像更新失败");
            }
        } catch (Exception e) {
            logger.error("更新头像失败: {}", e.getMessage());
            return ResultVO.error(500, "更新头像失败");
        }
    }
}
