package com.it_springboot.controller;

import com.it_springboot.entity.Company;
import com.it_springboot.entity.CompanyModification;
import com.it_springboot.entity.PageData;
import com.it_springboot.mapper.CompanyMapper;
import com.it_springboot.mapper.CompanyModificationMapper;
import com.it_springboot.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/company-modification")
public class CompanyModificationController {

    @Autowired
    private CompanyModificationMapper companyModificationMapper;

    @Autowired
    private CompanyMapper companyMapper;

    @GetMapping("/list")
    public ResultVO<PageData<Map<String, Object>>> getModificationList(HttpServletRequest request,
                                                                       @RequestParam(defaultValue = "1") Integer page,
                                                                       @RequestParam(defaultValue = "5") Integer pageSize,
                                                                       @RequestParam(required = false) String searchType,
                                                                       @RequestParam(required = false) String keyword) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            int offset = (page - 1) * pageSize;

            String whereClause = "WHERE 1=1";
            if (keyword != null && !keyword.isEmpty()) {
                if ("companyName".equals(searchType)) {
                    whereClause += " AND c.company_name LIKE CONCAT('%', '" + keyword + "', '%')";
                } else if ("auditStatus".equals(searchType)) {
                    if ("待审核".equals(keyword)) {
                        whereClause += " AND cm.audit_status = 0";
                    } else if ("审核通过".equals(keyword)) {
                        whereClause += " AND cm.audit_status = 1";
                    } else if ("审核不通过".equals(keyword) || "审核失败".equals(keyword)) {
                        whereClause += " AND cm.audit_status = 2";
                    }
                }
            }

            List<CompanyModification> modifications = companyModificationMapper.findWithPagination(whereClause, offset, pageSize);
            int total = companyModificationMapper.getTotal(whereClause);

            List<Map<String, Object>> dataList = new java.util.ArrayList<>();
            for (CompanyModification modification : modifications) {
                Map<String, Object> data = new HashMap<>();
                data.put("id", modification.getId());
                data.put("companyId", modification.getCompanyId());
                data.put("companyName", modification.getCompanyName());
                data.put("industry", modification.getIndustry());
                data.put("scale", modification.getScale());
                data.put("financingStage", modification.getFinancingStage());
                data.put("city", modification.getCity());
                data.put("logo", modification.getLogo());
                data.put("description", modification.getDescription());
                data.put("auditStatus", modification.getAuditStatus());
                data.put("auditRemark", modification.getAuditRemark());
                data.put("createTime", modification.getCreateTime());
                data.put("updateTime", modification.getUpdateTime());
                dataList.add(data);
            }

            PageData<Map<String, Object>> pageData = new PageData<>();
            pageData.setList(dataList);
            pageData.setTotal(total);

            return ResultVO.success("获取修改申请列表成功", pageData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取修改申请列表失败");
        }
    }

    @GetMapping("/detail/{id}")
    public ResultVO<CompanyModification> getModificationDetail(HttpServletRequest request, @PathVariable Long id) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            CompanyModification modification = companyModificationMapper.findById(id);
            if (modification == null) {
                return ResultVO.error(404, "修改申请不存在");
            }

            return ResultVO.success("获取修改申请详情成功", modification);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取修改申请详情失败");
        }
    }

    @PostMapping("/approve/{id}")
    public ResultVO<String> approveModification(HttpServletRequest request, @PathVariable Long id) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            CompanyModification modification = companyModificationMapper.findById(id);
            if (modification == null) {
                return ResultVO.error(404, "修改申请不存在");
            }

            if (modification.getAuditStatus() != 0) {
                return ResultVO.error(400, "该申请已审核");
            }

            Company company = new Company();
            company.setId(modification.getCompanyId());
            if (modification.getIndustry() != null) {
                company.setIndustry(modification.getIndustry());
            }
            if (modification.getScale() != null) {
                company.setScale(modification.getScale());
            }
            if (modification.getFinancingStage() != null) {
                company.setFinancingStage(modification.getFinancingStage());
            }
            if (modification.getCity() != null) {
                company.setCity(modification.getCity());
            }
            if (modification.getAddress() != null) {
                company.setAddress(modification.getAddress());
            }
            if (modification.getContactPhone() != null) {
                company.setContactPhone(modification.getContactPhone());
            }
            if (modification.getContactEmail() != null) {
                company.setContactEmail(modification.getContactEmail());
            }
            if (modification.getLogo() != null) {
                company.setLogo(modification.getLogo());
            }
            if (modification.getDescription() != null) {
                company.setDescription(modification.getDescription());
            }

            // 设置待审核状态为1（审核通过）
            company.setPendingAuditStatus(1);
            int rows = companyMapper.updateById(company);
            if (rows > 0) {
                companyModificationMapper.updateAuditStatus(id, 1, "审核通过");
                return ResultVO.success("审核通过成功", null);
            } else {
                return ResultVO.error(500, "更新企业信息失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "审核通过失败");
        }
    }

    @PostMapping("/reject/{id}")
    public ResultVO<String> rejectModification(HttpServletRequest request, @PathVariable Long id, @RequestBody Map<String, String> requestBody) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            CompanyModification modification = companyModificationMapper.findById(id);
            if (modification == null) {
                return ResultVO.error(404, "修改申请不存在");
            }

            if (modification.getAuditStatus() != 0) {
                return ResultVO.error(400, "该申请已审核");
            }

            String auditRemark = requestBody.get("auditRemark");
            if (auditRemark == null || auditRemark.isEmpty()) {
                auditRemark = "审核不通过";
            }

            int rows = companyModificationMapper.updateAuditStatus(id, 2, auditRemark);
            if (rows > 0) {
                // 设置企业待审核状态为2（审核不通过）
                Company company = companyMapper.findById(modification.getCompanyId());
                if (company != null) {
                    company.setPendingAuditStatus(2);
                    companyMapper.updateById(company);
                }
                return ResultVO.success("审核拒绝成功", null);
            } else {
                return ResultVO.error(500, "审核拒绝失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "审核拒绝失败");
        }
    }

    @GetMapping("/pending")
    public ResultVO<PageData<Map<String, Object>>> getPendingModifications(HttpServletRequest request,
                                                                            @RequestParam(defaultValue = "1") Integer page,
                                                                            @RequestParam(defaultValue = "5") Integer pageSize) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            int offset = (page - 1) * pageSize;

            List<CompanyModification> modifications = companyModificationMapper.findPendingModifications(offset, pageSize);
            int total = companyModificationMapper.countPendingModifications();

            List<Map<String, Object>> dataList = new java.util.ArrayList<>();
            for (CompanyModification modification : modifications) {
                Map<String, Object> data = new HashMap<>();
                data.put("id", modification.getId());
                data.put("companyId", modification.getCompanyId());
                data.put("companyName", modification.getCompanyName());
                data.put("industry", modification.getIndustry());
                data.put("scale", modification.getScale());
                data.put("financingStage", modification.getFinancingStage());
                data.put("city", modification.getCity());
                data.put("logo", modification.getLogo());
                data.put("description", modification.getDescription());
                data.put("auditStatus", modification.getAuditStatus());
                data.put("createTime", modification.getCreateTime());
                dataList.add(data);
            }

            PageData<Map<String, Object>> pageData = new PageData<>();
            pageData.setList(dataList);
            pageData.setTotal(total);

            return ResultVO.success("获取待审核申请列表成功", pageData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取待审核申请列表失败");
        }
    }
}
