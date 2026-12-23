package com.it_springboot.controller;

import com.it_springboot.entity.Company;
import com.it_springboot.entity.CompanyModification;
import com.it_springboot.entity.PageData;
import com.it_springboot.mapper.CompanyMapper;
import com.it_springboot.mapper.CompanyModificationMapper;
import com.it_springboot.util.PasswordUtil;
import com.it_springboot.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/company")
@CrossOrigin
public class CompanyController {

    @Autowired
    private CompanyMapper companyMapper;

    @Autowired
    private CompanyModificationMapper companyModificationMapper;

    @Autowired
    private PasswordUtil passwordUtil;

    @GetMapping("/list")
    public ResultVO<PageData<Company>> getCompanyList(HttpServletRequest request,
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
            String whereClause = "WHERE 1=1";
            if (keyword != null && !keyword.isEmpty()) {
                if ("companyName".equals(searchType)) {
                    whereClause += " AND company_name LIKE CONCAT('%', '" + keyword + "', '%')";
                } else if ("username".equals(searchType)) {
                    whereClause += " AND username LIKE CONCAT('%', '" + keyword + "', '%')";
                } else if ("industry".equals(searchType)) {
                    whereClause += " AND industry LIKE CONCAT('%', '" + keyword + "', '%')";
                } else if ("financingStage".equals(searchType)) {
                    whereClause += " AND financing_stage LIKE CONCAT('%', '" + keyword + "', '%')";
                } else if ("status".equals(searchType)) {
                    // 将汉字转换为状态值
                    if ("启用".equals(keyword)) {
                        whereClause += " AND status = 1";
                    } else if ("禁用".equals(keyword)) {
                        whereClause += " AND status = 0";
                    }
                } else if ("auditStatus".equals(searchType)) {
                    // 将汉字转换为审核状态值
                    if ("审核通过".equals(keyword)) {
                        whereClause += " AND audit_status = 1";
                    } else if ("待审核".equals(keyword)) {
                        whereClause += " AND audit_status = 0";
                    } else if ("审核不通过".equals(keyword) || "审核失败".equals(keyword)) {
                        whereClause += " AND audit_status = 2";
                    }
                }
            }

            // 获取分页数据
            List<Company> companyList = companyMapper.findWithPagination(whereClause, offset, pageSize);
            // 获取总数
            int total = companyMapper.getTotal(whereClause);

            PageData<Company> pageData = new PageData<>();
            pageData.setList(companyList);
            pageData.setTotal(total);

            return ResultVO.success("获取企业列表成功", pageData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取企业列表失败");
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
                return ResultVO.error(400, "企业ID不能为空");
            }

            // 重置密码为123456
            String defaultPassword = "123456";
            String encodedPassword = passwordUtil.encodePassword(defaultPassword);

            int rows = companyMapper.updatePassword(id, encodedPassword);
            if (rows > 0) {
                return ResultVO.success("密码重置成功，默认密码：123456", null);
            } else {
                return ResultVO.error(404, "企业不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "重置密码失败");
        }
    }

    @DeleteMapping("/{id}")
    public ResultVO<String> deleteCompany(HttpServletRequest request, @PathVariable Long id) {
        try {
            // 验证用户类型
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            if (id == null) {
                return ResultVO.error(400, "企业ID不能为空");
            }

            int rows = companyMapper.deleteById(id);
            if (rows > 0) {
                return ResultVO.success("删除企业成功", null);
            } else {
                return ResultVO.error(404, "企业不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "删除企业失败");
        }
    }

    @PostMapping("/batch-delete")
    public ResultVO<String> batchDeleteCompany(HttpServletRequest request, @RequestBody List<Long> ids) {
        try {
            // 验证用户类型
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            if (ids == null || ids.isEmpty()) {
                return ResultVO.error(400, "请选择要删除的企业");
            }

            int rows = companyMapper.batchDelete(ids);
            return ResultVO.success("批量删除成功，共删除" + rows + "条记录", null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "批量删除失败");
        }
    }

    @PostMapping("/update-status/{id}")
    public ResultVO<String> updateCompanyStatus(HttpServletRequest request, @PathVariable Long id, @RequestParam Integer status) {
        try {
            // 验证用户类型
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            if (id == null || status == null) {
                return ResultVO.error(400, "参数不能为空");
            }

            int rows = companyMapper.updateStatus(id, status);
            if (rows > 0) {
                return ResultVO.success("更新状态成功", null);
            } else {
                return ResultVO.error(404, "企业不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "更新状态失败");
        }
    }

    @PostMapping("/update-audit-status/{id}")
    public ResultVO<String> updateCompanyAuditStatus(HttpServletRequest request, @PathVariable Long id, @RequestParam Integer auditStatus) {
        try {
            // 验证用户类型
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            if (id == null || auditStatus == null) {
                return ResultVO.error(400, "参数不能为空");
            }

            int rows = companyMapper.updateAuditStatus(id, auditStatus);
            if (rows > 0) {
                return ResultVO.success("更新审核状态成功", null);
            } else {
                return ResultVO.error(404, "企业不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "更新审核状态失败");
        }
    }

    @GetMapping("/current")
    public ResultVO<Company> getCurrentCompany(HttpServletRequest request) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"company".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long companyId = (Long) request.getAttribute("userId");
            if (companyId == null) {
                return ResultVO.error(401, "未登录");
            }

            Company company = companyMapper.findById(companyId);
            if (company == null) {
                return ResultVO.error(404, "企业不存在");
            }

            return ResultVO.success("获取企业信息成功", company);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取企业信息失败");
        }
    }

    @PostMapping("/change-password")
    public ResultVO<String> changePassword(HttpServletRequest request, @RequestBody ChangePasswordRequest changePasswordRequest) {
        try {
            // 验证用户类型
            String userType = (String) request.getAttribute("userType");
            if (!"company".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            // 获取当前企业ID
            Long companyId = (Long) request.getAttribute("userId");
            if (companyId == null) {
                return ResultVO.error(401, "未登录");
            }

            // 验证参数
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

            // 获取当前企业信息
            Company company = companyMapper.findById(companyId);
            if (company == null) {
                return ResultVO.error(404, "企业不存在");
            }

            // 验证当前密码
            if (!passwordUtil.matches(changePasswordRequest.getOldPassword(), company.getPassword())) {
                return ResultVO.error(400, "当前密码错误");
            }

            // 更新密码
            String encodedPassword = passwordUtil.encodePassword(changePasswordRequest.getNewPassword());
            int rows = companyMapper.updatePassword(companyId, encodedPassword);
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

    @GetMapping("/detail/{id}")
    public ResultVO<Company> getCompanyDetail(@PathVariable Long id) {
        try {
            Company company = companyMapper.findById(id);
            if (company == null) {
                return ResultVO.error(404, "企业不存在");
            }

            return ResultVO.success("获取企业详情成功", company);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取企业详情失败");
        }
    }

    @PostMapping("/update-logo")
    public ResultVO<String> updateCompanyLogo(HttpServletRequest request, @RequestBody Map<String, String> logoData) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"company".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long companyId = (Long) request.getAttribute("userId");
            if (companyId == null) {
                return ResultVO.error(401, "未登录");
            }

            String logoUrl = logoData.get("logo");
            if (logoUrl == null || logoUrl.isEmpty()) {
                return ResultVO.error(400, "logo URL不能为空");
            }

            int rows = companyMapper.updateLogo(companyId, logoUrl);
            if (rows > 0) {
                return ResultVO.success("logo更新成功", null);
            } else {
                return ResultVO.error(500, "logo更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "logo更新失败");
        }
    }

    @PostMapping("/update")
    public ResultVO<String> updateCompany(HttpServletRequest request, @RequestBody CompanyUpdateRequest updateRequest) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"company".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long companyId = (Long) request.getAttribute("userId");
            if (companyId == null) {
                return ResultVO.error(401, "未登录");
            }

            Company company = companyMapper.findById(companyId);
            if (company == null) {
                return ResultVO.error(404, "企业不存在");
            }

            CompanyModification modification = new CompanyModification();
            modification.setCompanyId(companyId);
            modification.setCompanyName(company.getCompanyName());
            
            if (updateRequest.getIndustry() != null && !updateRequest.getIndustry().isEmpty()) {
                modification.setIndustry(updateRequest.getIndustry());
            }
            if (updateRequest.getScale() != null && !updateRequest.getScale().isEmpty()) {
                modification.setScale(updateRequest.getScale());
            }
            if (updateRequest.getFinancingStage() != null && !updateRequest.getFinancingStage().isEmpty()) {
                modification.setFinancingStage(updateRequest.getFinancingStage());
            }
            if (updateRequest.getCity() != null && !updateRequest.getCity().isEmpty()) {
                modification.setCity(updateRequest.getCity());
            }
            if (updateRequest.getAddress() != null && !updateRequest.getAddress().isEmpty()) {
                modification.setAddress(updateRequest.getAddress());
            }
            if (updateRequest.getPhone() != null && !updateRequest.getPhone().isEmpty()) {
                modification.setContactPhone(updateRequest.getPhone());
            }
            if (updateRequest.getEmail() != null && !updateRequest.getEmail().isEmpty()) {
                modification.setContactEmail(updateRequest.getEmail());
            }
            if (updateRequest.getDescription() != null && !updateRequest.getDescription().isEmpty()) {
                modification.setDescription(updateRequest.getDescription());
            }
            if (updateRequest.getLogo() != null && !updateRequest.getLogo().isEmpty()) {
                modification.setLogo(updateRequest.getLogo());
            }

            modification.setAuditStatus(0);

            int rows = companyModificationMapper.insert(modification);
            if (rows > 0) {
                // 设置企业待审核状态为0（待审核）
                company.setPendingAuditStatus(0);
                companyMapper.updateById(company);
                return ResultVO.success("提交修改申请成功，请等待管理员审核", null);
            } else {
                return ResultVO.error(500, "提交修改申请失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "提交修改申请失败");
        }
    }

    // 内部静态类用于接收密码修改请求
    public static class ChangePasswordRequest {
        private String oldPassword;
        private String newPassword;
        private String confirmPassword;

        // Getters and Setters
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

    // 内部静态类用于接收企业信息更新请求
    public static class CompanyUpdateRequest {
        private String industry;
        private String scale;
        private String financingStage;
        private String city;
        private String address;
        private String phone;
        private String email;
        private String description;
        private String logo;

        public String getIndustry() {
            return industry;
        }

        public void setIndustry(String industry) {
            this.industry = industry;
        }

        public String getScale() {
            return scale;
        }

        public void setScale(String scale) {
            this.scale = scale;
        }

        public String getFinancingStage() {
            return financingStage;
        }

        public void setFinancingStage(String financingStage) {
            this.financingStage = financingStage;
        }

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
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

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getLogo() {
            return logo;
        }

        public void setLogo(String logo) {
            this.logo = logo;
        }
    }
}
