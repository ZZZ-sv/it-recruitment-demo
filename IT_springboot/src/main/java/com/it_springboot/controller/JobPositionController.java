package com.it_springboot.controller;

import com.it_springboot.entity.JobPosition;
import com.it_springboot.entity.PageData;
import com.it_springboot.mapper.JobPositionMapper;
import com.it_springboot.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/job")
public class JobPositionController {

    @Autowired
    private JobPositionMapper jobPositionMapper;

    @GetMapping("/list")
    public ResultVO<PageData<JobPosition>> getJobPositionList(HttpServletRequest request,
                                                              @RequestParam(defaultValue = "1") Integer page,
                                                              @RequestParam(defaultValue = "5") Integer pageSize,
                                                              @RequestParam(required = false) String searchType,
                                                              @RequestParam(required = false) String keyword) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"company".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long companyId = (Long) request.getAttribute("userId");
            if (companyId == null) {
                return ResultVO.error(401, "未登录");
            }

            int offset = (page - 1) * pageSize;

            List<JobPosition> jobList;
            int total;

            if (searchType != null && !searchType.isEmpty() && keyword != null && !keyword.isEmpty()) {
                jobList = jobPositionMapper.findByCompanyIdWithSearch(companyId, searchType, keyword, offset, pageSize);
                total = jobPositionMapper.countByCompanyIdWithSearch(companyId, searchType, keyword);
            } else {
                jobList = jobPositionMapper.findByCompanyIdWithPagination(companyId, offset, pageSize);
                total = jobPositionMapper.countByCompanyId(companyId);
            }

            PageData<JobPosition> pageData = new PageData<>();
            pageData.setList(jobList);
            pageData.setTotal(total);

            return ResultVO.success("获取职位列表成功", pageData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取职位列表失败");
        }
    }

    @GetMapping("/{id}")
    public ResultVO<JobPosition> getJobPositionById(HttpServletRequest request, @PathVariable Long id) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"company".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long companyId = (Long) request.getAttribute("userId");
            if (companyId == null) {
                return ResultVO.error(401, "未登录");
            }

            JobPosition jobPosition = jobPositionMapper.findById(id);
            if (jobPosition == null) {
                return ResultVO.error(404, "职位不存在");
            }

            if (!jobPosition.getCompanyId().equals(companyId)) {
                return ResultVO.error(403, "无权访问该职位");
            }

            return ResultVO.success("获取职位信息成功", jobPosition);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取职位信息失败");
        }
    }

    @PostMapping("/create")
    public ResultVO<String> createJobPosition(HttpServletRequest request, @RequestBody JobPosition jobPosition) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"company".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long companyId = (Long) request.getAttribute("userId");
            if (companyId == null) {
                return ResultVO.error(401, "未登录");
            }

            jobPosition.setCompanyId(companyId);
            jobPosition.setStatus(0);
            jobPosition.setViewCount(0);
            jobPosition.setCollectCount(0);
            jobPosition.setPublishTime(java.time.LocalDateTime.now());

            int rows = jobPositionMapper.insert(jobPosition);
            if (rows > 0) {
                return ResultVO.success("创建职位成功", null);
            } else {
                return ResultVO.error(500, "创建职位失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "创建职位失败");
        }
    }

    @PutMapping("/update/{id}")
    public ResultVO<String> updateJobPosition(HttpServletRequest request, @PathVariable Long id, @RequestBody JobPosition jobPosition) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"company".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long companyId = (Long) request.getAttribute("userId");
            if (companyId == null) {
                return ResultVO.error(401, "未登录");
            }

            JobPosition existingJob = jobPositionMapper.findById(id);
            if (existingJob == null) {
                return ResultVO.error(404, "职位不存在");
            }

            if (!existingJob.getCompanyId().equals(companyId)) {
                return ResultVO.error(403, "无权修改该职位");
            }

            jobPosition.setId(id);
            jobPosition.setCompanyId(companyId);

            int rows = jobPositionMapper.updateById(jobPosition);
            if (rows > 0) {
                return ResultVO.success("更新职位成功", null);
            } else {
                return ResultVO.error(500, "更新职位失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "更新职位失败");
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResultVO<String> deleteJobPosition(HttpServletRequest request, @PathVariable Long id) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"company".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            Long companyId = (Long) request.getAttribute("userId");
            if (companyId == null) {
                return ResultVO.error(401, "未登录");
            }

            JobPosition existingJob = jobPositionMapper.findById(id);
            if (existingJob == null) {
                return ResultVO.error(404, "职位不存在");
            }

            if (!existingJob.getCompanyId().equals(companyId)) {
                return ResultVO.error(403, "无权删除该职位");
            }

            int rows = jobPositionMapper.deleteById(id);
            if (rows > 0) {
                return ResultVO.success("删除职位成功", null);
            } else {
                return ResultVO.error(500, "删除职位失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "删除职位失败");
        }
    }

    @GetMapping("/admin/list")
    public ResultVO<PageData<JobPosition>> getAdminJobPositionList(HttpServletRequest request,
                                                                  @RequestParam(defaultValue = "1") Integer page,
                                                                  @RequestParam(defaultValue = "5") Integer pageSize,
                                                                  @RequestParam(required = false) Integer status,
                                                                  @RequestParam(required = false) String searchType,
                                                                  @RequestParam(required = false) String keyword) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            int offset = (page - 1) * pageSize;
            List<JobPosition> jobList;
            int total;

            if (status != null) {
                jobList = jobPositionMapper.findByStatusWithPagination(status, offset, pageSize);
                total = jobPositionMapper.countByStatus(status);
            } else if (searchType != null && !searchType.isEmpty() && keyword != null && !keyword.isEmpty()) {
                jobList = jobPositionMapper.findAllJobsWithSearch(searchType, keyword, offset, pageSize);
                total = jobPositionMapper.countAllJobsWithSearch(searchType, keyword);
            } else {
                jobList = jobPositionMapper.findAllJobsWithPagination(offset, pageSize);
                total = jobPositionMapper.countAllJobs();
            }

            PageData<JobPosition> pageData = new PageData<>();
            pageData.setList(jobList);
            pageData.setTotal(total);

            return ResultVO.success("获取职位列表成功", pageData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取职位列表失败");
        }
    }

    @PutMapping("/admin/approve/{id}")
    public ResultVO<String> approveJobPosition(HttpServletRequest request, @PathVariable Long id, @RequestBody JobPosition jobPosition) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            JobPosition existingJob = jobPositionMapper.findById(id);
            if (existingJob == null) {
                return ResultVO.error(404, "职位不存在");
            }

            if (jobPosition.getStatus() == null) {
                return ResultVO.error(400, "状态不能为空");
            }

            existingJob.setStatus(jobPosition.getStatus());

            int rows = jobPositionMapper.updateById(existingJob);
            if (rows > 0) {
                String message = jobPosition.getStatus() == 1 ? "审核通过" : "审核拒绝";
                return ResultVO.success(message, null);
            } else {
                return ResultVO.error(500, "审核失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "审核失败");
        }
    }

    @DeleteMapping("/admin/delete/{id}")
    public ResultVO<String> adminDeleteJobPosition(HttpServletRequest request, @PathVariable Long id) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            JobPosition existingJob = jobPositionMapper.findById(id);
            if (existingJob == null) {
                return ResultVO.error(404, "职位不存在");
            }

            int rows = jobPositionMapper.deleteById(id);
            if (rows > 0) {
                return ResultVO.success("删除职位成功", null);
            } else {
                return ResultVO.error(500, "删除职位失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "删除职位失败");
        }
    }

    @DeleteMapping("/admin/batch-delete")
    public ResultVO<String> adminBatchDeleteJobPositions(HttpServletRequest request, @RequestBody java.util.Map<String, java.util.List<Long>> requestBody) {
        try {
            String userType = (String) request.getAttribute("userType");
            if (!"admin".equals(userType)) {
                return ResultVO.error(403, "权限不足");
            }

            java.util.List<Long> ids = requestBody.get("ids");
            if (ids == null || ids.isEmpty()) {
                return ResultVO.error(400, "请选择要删除的职位");
            }

            int totalDeleted = 0;
            for (Long id : ids) {
                JobPosition existingJob = jobPositionMapper.findById(id);
                if (existingJob != null) {
                    int rows = jobPositionMapper.deleteById(id);
                    totalDeleted += rows;
                }
            }

            if (totalDeleted > 0) {
                return ResultVO.success("成功删除 " + totalDeleted + " 个职位", null);
            } else {
                return ResultVO.error(500, "批量删除失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "批量删除失败");
        }
    }

    @GetMapping("/by-category")
    public ResultVO<PageData<JobPosition>> getJobsByCategory(@RequestParam String category,
                                                                @RequestParam(defaultValue = "1") Integer page,
                                                                @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            int offset = (page - 1) * pageSize;
            List<JobPosition> jobList = jobPositionMapper.findJobsByCategory(category, offset, pageSize);
            int total = jobPositionMapper.countJobsByCategory(category);

            PageData<JobPosition> pageData = new PageData<>();
            pageData.setList(jobList);
            pageData.setTotal(total);

            return ResultVO.success("获取行业职位成功", pageData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取行业职位失败");
        }
    }

    @GetMapping("/detail/{id}")
    public ResultVO<JobPosition> getJobDetail(@PathVariable Long id) {
        try {
            // 增加浏览量
            jobPositionMapper.incrementViewCount(id);
            
            JobPosition jobPosition = jobPositionMapper.findById(id);
            if (jobPosition == null) {
                return ResultVO.error(404, "职位不存在");
            }

            return ResultVO.success("获取职位详情成功", jobPosition);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取职位详情失败");
        }
    }

    @GetMapping("/company/{companyId}")
    public ResultVO<PageData<JobPosition>> getJobsByCompany(@PathVariable Long companyId,
                                                              @RequestParam(defaultValue = "1") Integer page,
                                                              @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            int offset = (page - 1) * pageSize;
            List<JobPosition> jobList = jobPositionMapper.findApprovedJobsByCompanyId(companyId, offset, pageSize);
            int total = jobPositionMapper.countApprovedJobsByCompanyId(companyId);

            PageData<JobPosition> pageData = new PageData<>();
            pageData.setList(jobList);
            pageData.setTotal(total);

            return ResultVO.success("获取企业职位成功", pageData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取企业职位失败");
        }
    }

    @GetMapping("/latest")
    public ResultVO<PageData<JobPosition>> getLatestJobs(@RequestParam(defaultValue = "1") Integer page,
                                                          @RequestParam(defaultValue = "3") Integer pageSize) {
        try {
            int offset = (page - 1) * pageSize;
            List<JobPosition> jobList = jobPositionMapper.findLatestJobs(offset, pageSize);
            int total = jobPositionMapper.countLatestJobs();

            PageData<JobPosition> pageData = new PageData<>();
            pageData.setList(jobList);
            pageData.setTotal(total);

            return ResultVO.success("获取最新职位成功", pageData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取最新职位失败");
        }
    }

    @GetMapping("/filter")
    public ResultVO<PageData<JobPosition>> getJobsWithFilters(@RequestParam(required = false) String keyword,
                                                                @RequestParam(required = false) String experienceRequired,
                                                                @RequestParam(required = false) String workType,
                                                                @RequestParam(required = false) String educationRequired,
                                                                @RequestParam(required = false) String salaryRange,
                                                                @RequestParam(defaultValue = "1") Integer page,
                                                                @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            int offset = (page - 1) * pageSize;
            List<JobPosition> jobList = jobPositionMapper.findJobsWithFilters(keyword, experienceRequired, workType, educationRequired, salaryRange, offset, pageSize);
            int total = jobPositionMapper.countJobsWithFilters(keyword, experienceRequired, workType, educationRequired, salaryRange);

            PageData<JobPosition> pageData = new PageData<>();
            pageData.setList(jobList);
            pageData.setTotal(total);

            return ResultVO.success("获取职位成功", pageData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取职位失败");
        }
    }
}
