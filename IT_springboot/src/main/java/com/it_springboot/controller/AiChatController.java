package com.it_springboot.controller;

import com.it_springboot.dto.AiChatMessageDTO;
import com.it_springboot.dto.AiChatRequest;
import com.it_springboot.dto.AiChatResponse;
import com.it_springboot.service.AiChatService;
import com.it_springboot.util.JwtUtil;
import com.it_springboot.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai-chat")
public class AiChatController {

    @Autowired
    private AiChatService aiChatService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/chat")
    public ResultVO<AiChatResponse> chat(@RequestHeader("Authorization") String authHeader, @RequestBody AiChatRequest request) {
        try {
            String token = authHeader.replace("Bearer ", "");
            Long userId = jwtUtil.getUserIdFromToken(token);
            String userType = jwtUtil.getUserTypeFromToken(token);

            if (!"jobseeker".equals(userType)) {
                return ResultVO.error("只有求职者可以使用AI智能客服");
            }

            AiChatResponse response = aiChatService.chat(userId, "jobseeker", request);
            return ResultVO.success(response);

        } catch (Exception e) {
            return ResultVO.error("AI聊天失败: " + e.getMessage());
        }
    }

    @GetMapping("/history")
    public ResultVO<List<AiChatMessageDTO>> getHistory(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            Long userId = jwtUtil.getUserIdFromToken(token);
            String userType = jwtUtil.getUserTypeFromToken(token);

            if (!"jobseeker".equals(userType)) {
                return ResultVO.error("只有求职者可以访问AI聊天记录");
            }

            List<AiChatMessageDTO> history = aiChatService.getHistory(userId, "jobseeker");
            return ResultVO.success(history);

        } catch (Exception e) {
            return ResultVO.error("获取聊天记录失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/history")
    public ResultVO<String> clearHistory(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            Long userId = jwtUtil.getUserIdFromToken(token);
            String userType = jwtUtil.getUserTypeFromToken(token);

            if (!"jobseeker".equals(userType)) {
                return ResultVO.error("只有求职者可以清除AI聊天记录");
            }

            boolean result = aiChatService.clearHistory(userId, "jobseeker");
            return ResultVO.success(result ? "聊天记录已清除" : "清除失败");

        } catch (Exception e) {
            return ResultVO.error("清除聊天记录失败: " + e.getMessage());
        }
    }
}
