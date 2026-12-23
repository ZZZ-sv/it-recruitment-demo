package com.it_springboot.controller;

import com.it_springboot.entity.JobSeeker;
import com.it_springboot.entity.PageData;
import com.it_springboot.mapper.JobSeekerMapper;
import com.it_springboot.util.PasswordUtil;
import com.it_springboot.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/user")
public class JobSeekerController {

    @Autowired
    private JobSeekerMapper jobSeekerMapper;

    @Autowired
    private PasswordUtil passwordUtil;

    @Value("${upload.path}")
    private String uploadPath;

    @GetMapping("/list")
    public ResultVO<PageData<JobSeeker>> getUserList(HttpServletRequest request,
                                                     @RequestParam(defaultValue = "1") Integer page,
                                                     @RequestParam(defaultValue = "5") Integer pageSize,
                                                     @RequestParam(required = false) String searchType,
                                                     @RequestParam(required = false) String keyword) {
        try {
            // 验证用户类型
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            // 计算偏移量
            int offset = (page - 1) * pageSize;

            // 构建查询条件
            String whereClause = "1=1";
            if (keyword != null && !keyword.isEmpty()) {
                if ("username".equals(searchType)) {
                    whereClause += " AND username LIKE CONCAT('%', '" + keyword + "', '%')";
                } else if ("realName".equals(searchType)) {
                    whereClause += " AND real_name LIKE CONCAT('%', '" + keyword + "', '%')";
                } else if ("phone".equals(searchType)) {
                    whereClause += " AND phone LIKE CONCAT('%', '" + keyword + "', '%')";
                } else if ("email".equals(searchType)) {
                    whereClause += " AND email LIKE CONCAT('%', '" + keyword + "', '%')";
                } else if ("status".equals(searchType)) {
                    // 将汉字转换为状态值
                    if ("启用".equals(keyword)) {
                        whereClause += " AND status = 1";
                    } else if ("禁用".equals(keyword)) {
                        whereClause += " AND status = 0";
                    }
                }
            }

            // 获取分页数据
            List<JobSeeker> userList = jobSeekerMapper.findWithPagination(offset, pageSize, whereClause);
            // 获取总数
            int total = jobSeekerMapper.countTotal(whereClause);

            PageData<JobSeeker> pageData = new PageData<>();
            pageData.setList(userList);
            pageData.setTotal(total);

            return ResultVO.success("获取用户列表成功", pageData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取用户列表失败");
        }
    }

    @PostMapping("/reset-password/{id}")
    public ResultVO<String> resetPassword(HttpServletRequest request, @PathVariable Long id) {
        try {
            // 验证用户类型
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            if (id == null) {
                return ResultVO.error(400, "用户ID不能为空");
            }

            // 重置密码为123456
            String defaultPassword = "123456";
            String encodedPassword = passwordUtil.encodePassword(defaultPassword);

            int rows = jobSeekerMapper.resetPassword(id, encodedPassword);
            if (rows > 0) {
                return ResultVO.success("密码重置成功，默认密码：123456", null);
            } else {
                return ResultVO.error(404, "用户不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "重置密码失败");
        }
    }

    @DeleteMapping("/{id}")
    public ResultVO<String> deleteUser(HttpServletRequest request, @PathVariable Long id) {
        try {
            // 验证用户类型
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            if (id == null) {
                return ResultVO.error(400, "用户ID不能为空");
            }

            int rows = jobSeekerMapper.deleteById(id);
            if (rows > 0) {
                return ResultVO.success("删除用户成功", null);
            } else {
                return ResultVO.error(404, "用户不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "删除用户失败");
        }
    }

    @PostMapping("/batch-delete")
    public ResultVO<String> batchDeleteUser(HttpServletRequest request, @RequestBody List<Long> ids) {
        try {
            // 验证用户类型
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            if (ids == null || ids.isEmpty()) {
                return ResultVO.error(400, "请选择要删除的用户");
            }

            int rows = jobSeekerMapper.batchDelete(ids);
            return ResultVO.success("批量删除成功，共删除" + rows + "条记录", null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "批量删除失败");
        }
    }

    @PostMapping("/update-status/{id}")
    public ResultVO<String> updateUserStatus(HttpServletRequest request, @PathVariable Long id, @RequestParam Integer status) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            if (id == null || status == null) {
                return ResultVO.error(400, "参数不能为空");
            }

            int rows = jobSeekerMapper.updateStatus(id, status);
            if (rows > 0) {
                return ResultVO.success("更新状态成功", null);
            } else {
                return ResultVO.error(404, "用户不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "更新状态失败");
        }
    }

    @PostMapping("/change-password")
    public ResultVO<String> changePassword(HttpServletRequest request, @RequestBody ChangePasswordRequest changePasswordRequest) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            if (changePasswordRequest.getOldPassword() == null || changePasswordRequest.getOldPassword().isEmpty()) {
                return ResultVO.error(400, "当前密码不能为空");
            }
            if (changePasswordRequest.getNewPassword() == null || changePasswordRequest.getNewPassword().isEmpty()) {
                return ResultVO.error(400, "新密码不能为空");
            }
            if (changePasswordRequest.getConfirmPassword() == null || changePasswordRequest.getConfirmPassword().isEmpty()) {
                return ResultVO.error(400, "确认密码不能为空");
            }
            if (!changePasswordRequest.getNewPassword().equals(changePasswordRequest.getConfirmPassword())) {
                return ResultVO.error(400, "新密码和确认密码不一致");
            }

            JobSeeker jobSeeker = jobSeekerMapper.findById(userId);
            if (jobSeeker == null) {
                return ResultVO.error(404, "用户不存在");
            }

            if (!passwordUtil.matches(changePasswordRequest.getOldPassword(), jobSeeker.getPassword())) {
                return ResultVO.error(400, "当前密码错误");
            }

            String encodedPassword = passwordUtil.encodePassword(changePasswordRequest.getNewPassword());
            int rows = jobSeekerMapper.updatePassword(userId, encodedPassword);
            if (rows > 0) {
                return ResultVO.success("密码修改成功", null);
            } else {
                return ResultVO.error(500, "密码修改失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "密码修改失败");
        }
    }

    @PostMapping("/bind-phone")
    public ResultVO<String> bindPhone(HttpServletRequest request, @RequestBody BindPhoneRequest bindPhoneRequest) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            if (bindPhoneRequest.getNewPhone() == null || bindPhoneRequest.getNewPhone().isEmpty()) {
                return ResultVO.error(400, "新手机号不能为空");
            }

            if (bindPhoneRequest.getPassword() == null || bindPhoneRequest.getPassword().isEmpty()) {
                return ResultVO.error(400, "当前密码不能为空");
            }

            JobSeeker jobSeeker = jobSeekerMapper.findById(userId);
            if (jobSeeker == null) {
                return ResultVO.error(404, "用户不存在");
            }

            if (!passwordUtil.matches(bindPhoneRequest.getPassword(), jobSeeker.getPassword())) {
                return ResultVO.error(400, "当前密码错误");
            }

            if (jobSeeker.getPhone() != null && jobSeeker.getPhone().equals(bindPhoneRequest.getNewPhone())) {
                return ResultVO.error(400, "新手机号不能与当前手机号相同");
            }

            JobSeeker existingByPhone = jobSeekerMapper.findByPhone(bindPhoneRequest.getNewPhone());
            if (existingByPhone != null) {
                return ResultVO.error(400, "该手机号已被使用");
            }

            int rows = jobSeekerMapper.updatePhone(userId, bindPhoneRequest.getNewPhone());
            if (rows > 0) {
                return ResultVO.success("手机号绑定成功", null);
            } else {
                return ResultVO.error(500, "手机号绑定失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "手机号绑定失败");
        }
    }

    /**
     * 上传用户头像
     */
    @PostMapping("/avatar")
    public ResultVO<String> uploadAvatar(HttpServletRequest request, @RequestParam("file") MultipartFile file) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            if (file.isEmpty()) {
                return ResultVO.error(400, "文件不能为空");
            }

            String contentType = file.getContentType();
            if (contentType == null || (!contentType.startsWith("image/jpeg") && 
                !contentType.startsWith("image/png") && 
                !contentType.startsWith("image/gif") && 
                !contentType.startsWith("image/webp"))) {
                return ResultVO.error(400, "只支持jpg、jpeg、png、gif或webp格式的图片");
            }

            long fileSize = file.getSize();
            long maxSize = 5 * 1024 * 1024;
            if (fileSize > maxSize) {
                return ResultVO.error(400, "图片大小不能超过5MB");
            }

            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String newFilename = UUID.randomUUID().toString() + fileExtension;

            String avatarUploadDir = uploadPath + File.separator + "avatars" + File.separator;
            Path uploadPathObj = Paths.get(avatarUploadDir);
            if (!Files.exists(uploadPathObj)) {
                Files.createDirectories(uploadPathObj);
            }

            Path filePath = uploadPathObj.resolve(newFilename);
            file.transferTo(filePath.toFile());

            String avatarUrl = "/uploads/avatars/" + newFilename;

            int rows = jobSeekerMapper.updateAvatar(userId, avatarUrl);
            if (rows > 0) {
                return ResultVO.success("头像上传成功", avatarUrl);
            } else {
                return ResultVO.error(500, "头像上传失败");
            }
        } catch (IOException e) {
            e.printStackTrace();
            return ResultVO.error(500, "文件上传失败");
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "头像上传失败");
        }
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/profile")
    public ResultVO<JobSeeker> getUserProfile(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            JobSeeker jobSeeker = jobSeekerMapper.findById(userId);
            if (jobSeeker == null) {
                return ResultVO.error(404, "用户不存在");
            }

            return ResultVO.success("获取用户信息成功", jobSeeker);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取用户信息失败");
        }
    }

    /**
     * 更新当前用户信息
     */
    @PutMapping("/profile")
    public ResultVO<String> updateUserProfile(HttpServletRequest request, @RequestBody UpdateProfileRequest updateProfileRequest) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"jobseeker".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                return ResultVO.error(401, "未登录");
            }

            if (updateProfileRequest.getRealName() == null || updateProfileRequest.getRealName().isEmpty()) {
                return ResultVO.error(400, "真实姓名不能为空");
            }
            if (updateProfileRequest.getPhone() == null || updateProfileRequest.getPhone().isEmpty()) {
                return ResultVO.error(400, "电话不能为空");
            }
            if (updateProfileRequest.getEmail() == null || updateProfileRequest.getEmail().isEmpty()) {
                return ResultVO.error(400, "邮箱不能为空");
            }
            if (updateProfileRequest.getGender() == null) {
                return ResultVO.error(400, "性别不能为空");
            }

            int rows = jobSeekerMapper.updateProfile(
                userId,
                updateProfileRequest.getRealName(),
                updateProfileRequest.getPhone(),
                updateProfileRequest.getEmail(),
                updateProfileRequest.getGender()
            );

            if (rows > 0) {
                return ResultVO.success("更新用户信息成功", null);
            } else {
                return ResultVO.error(500, "更新用户信息失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "更新用户信息失败");
        }
    }

    public static class ChangePasswordRequest {
        private String oldPassword;
        private String newPassword;
        private String confirmPassword;

        public String getOldPassword() {
            return oldPassword;
        }

        public void setOldPassword(String oldPassword) {
            this.oldPassword = oldPassword;
        }

        public String getNewPassword() {
            return newPassword;
        }

        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }

        public String getConfirmPassword() {
            return confirmPassword;
        }

        public void setConfirmPassword(String confirmPassword) {
            this.confirmPassword = confirmPassword;
        }
    }

    public static class BindPhoneRequest {
        private String newPhone;
        private String password;

        public String getNewPhone() {
            return newPhone;
        }

        public void setNewPhone(String newPhone) {
            this.newPhone = newPhone;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    public static class UpdateProfileRequest {
        private String realName;
        private String phone;
        private String email;
        private Integer gender;

        public String getRealName() {
            return realName;
        }

        public void setRealName(String realName) {
            this.realName = realName;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public Integer getGender() {
            return gender;
        }

        public void setGender(Integer gender) {
            this.gender = gender;
        }
    }
}
