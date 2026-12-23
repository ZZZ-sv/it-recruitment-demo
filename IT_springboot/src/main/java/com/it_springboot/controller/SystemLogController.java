package com.it_springboot.controller;

import com.it_springboot.service.SystemLogService;
import com.it_springboot.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/log")
@CrossOrigin
public class SystemLogController {

    @Autowired
    private SystemLogService systemLogService;

    private String convertLogType(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return keyword;
        }
        Map<String, String> typeMap = new HashMap<>();
        typeMap.put("操作日志", "operation");
        typeMap.put("系统日志", "system");
        typeMap.put("异常日志", "error");

        String normalized = keyword.trim();
        if (typeMap.containsKey(normalized)) {
            return typeMap.get(normalized);
        }
        return keyword;
    }

    /**
     * 分页获取系统日志列表
     * @param page 页码
     * @param pageSize 每页大小
     * @param keyword 搜索关键词
     * @param searchType 搜索类型
     * @return 日志列表
     */
    @GetMapping("/list")
    public ResultVO getLogList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String searchType) {
        try {
            String convertedKeyword = keyword;
            if ("type".equals(searchType)) {
                convertedKeyword = convertLogType(keyword);
            }

            Map<String, Object> params = new HashMap<>();
            params.put("start", (page - 1) * pageSize);
            params.put("pageSize", pageSize);
            params.put("keyword", convertedKeyword);
            params.put("searchType", searchType);

            var logList = systemLogService.getLogList(params);
            var total = systemLogService.getLogCount(params);

            Map<String, Object> data = new HashMap<>();
            data.put("list", logList);
            data.put("total", total);

            return ResultVO.success("获取日志列表成功", data);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取日志列表失败");
        }
    }

    /**
     * 批量删除日志
     * @param ids 日志ID列表
     * @return 删除结果
     */
    @PostMapping("/delete")
    public ResultVO deleteLogs(@RequestBody Map<String, List<Long>> params) {
        try {
            List<Long> ids = params.get("ids");
            if (ids == null || ids.isEmpty()) {
                return ResultVO.error(400, "请选择要删除的日志");
            }

            systemLogService.deleteByIds(ids);
            return ResultVO.success("删除成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "删除失败");
        }
    }
}
