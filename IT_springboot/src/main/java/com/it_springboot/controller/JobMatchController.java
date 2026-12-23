package com.it_springboot.controller;

import com.it_springboot.dto.ResumeMatchResult;
import com.it_springboot.service.JobResumeMatcher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/match")
@CrossOrigin(origins = "*")
public class JobMatchController {

    @Autowired
    private JobResumeMatcher jobResumeMatcher;

    @PostMapping("/job/{companyId}/{positionId}")
    public List<ResumeMatchResult> matchResumesForJob(
            @PathVariable Long companyId,
            @PathVariable Long positionId,
            @RequestBody List<Long> resumeIds) {
        return jobResumeMatcher.matchResumesForJob(companyId, positionId, resumeIds);
    }

    @PostMapping("/resume/{resumeId}")
    public List<ResumeMatchResult> matchJobsForResume(
            @PathVariable Long resumeId,
            @RequestBody List<Long> positionIds) {
        return jobResumeMatcher.matchJobsForResume(resumeId, positionIds);
    }
}