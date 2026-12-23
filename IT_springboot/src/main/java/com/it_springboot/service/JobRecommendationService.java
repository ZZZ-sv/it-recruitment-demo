package com.it_springboot.service;

import com.it_springboot.dto.JobRecommendationDTO;
import com.it_springboot.dto.UserProfileDTO;

import java.util.List;

public interface JobRecommendationService {

    List<JobRecommendationDTO> getRecommendations(Long seekerId, int topN);

    List<JobRecommendationDTO> getRecommendationsByCategory(Long seekerId, String category, int topN);

    UserProfileDTO getUserProfile(Long seekerId);

    List<JobRecommendationDTO> refreshRecommendations(Long seekerId, int topN);

    List<JobRecommendationDTO> getUserBasedRecommendations(Long seekerId, int topN);

    List<JobRecommendationDTO> getUserBasedRecommendationsByCategory(Long seekerId, String category, int topN);

    List<JobRecommendationDTO> getHybridRecommendations(Long seekerId, int topN);

    List<JobRecommendationDTO> getHybridRecommendationsByCategory(Long seekerId, String category, int topN);
}
