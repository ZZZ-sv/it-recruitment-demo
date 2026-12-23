package com.it_springboot.controller;

import com.it_springboot.dto.MatchWeightConfigDTO;
import com.it_springboot.service.MatchWeightConfigService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/match/weight")
public class MatchWeightConfigController {

    @Autowired
    private MatchWeightConfigService matchWeightConfigService;

    @PostMapping("/config")
    public ResponseEntity<String> saveMatchWeightConfig(
            HttpServletRequest request,
            @RequestBody MatchWeightConfigDTO configDTO) {
        try {
            Long companyId = (Long) request.getAttribute("companyId");
            if (companyId == null) {
                return ResponseEntity.status(401).body("未授权访问");
            }
            
            matchWeightConfigService.saveMatchWeightConfig(companyId, configDTO);
            return ResponseEntity.ok("权重配置保存成功");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("权重配置保存失败: " + e.getMessage());
        }
    }
}
