package com.it_springboot.interceptor;

import com.it_springboot.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行OPTIONS请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 放行公开接口
        String requestURI = request.getRequestURI();
        if (isPublicEndpoint(requestURI)) {
            return true;
        }

        // 获取token
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"code\":401,\"message\":\"未授权访问\"}");
            return false;
        }

        token = token.substring(7); // 去掉"Bearer "前缀

        try {
            // 验证token
            if (jwtUtil.isTokenExpired(token)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"code\":401,\"message\":\"令牌已过期\"}");
                return false;
            }

            // 将用户信息存入request属性
            Long userId = jwtUtil.getUserIdFromToken(token);
            String userType = jwtUtil.getUserTypeFromToken(token);
            
            request.setAttribute("userId", userId);
            request.setAttribute("userType", userType);

            // 对于企业用户，userId就是companyId
            if ("company".equals(userType)) {
                request.setAttribute("companyId", userId);
            }

            // 检查权限
            if (!hasPermission(requestURI, userType)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("{\"code\":403,\"message\":\"权限不足\"}");
                return false;
            }

            return true;

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"code\":401,\"message\":\"令牌无效\"}");
            return false;
        }
    }

    /**
     * 判断是否为公开接口
     */
    private boolean isPublicEndpoint(String uri) {
        return uri.startsWith("/api/auth/") || 
               uri.startsWith("/swagger") || 
               uri.startsWith("/v3/api-docs") ||
               uri.startsWith("/webjars/") ||
               uri.equals("/api/announcement/published") ||
               uri.startsWith("/api/public/search/") ||
               uri.startsWith("/api/public/statistics") ||
               uri.equals("/api/industry/all") ||
               uri.startsWith("/api/job/by-category") ||
               uri.equals("/api/job/latest") ||
               uri.equals("/api/job/filter") ||
               uri.startsWith("/api/job/detail/") ||
               uri.startsWith("/api/company/detail/") ||
               uri.startsWith("/api/job/company/") ||
               uri.startsWith("/api/upload/") ||
               uri.equals("/api/carousel/enabled") ||
               uri.equals("/error");
    }

    /**
     * 检查用户权限
     */
    private boolean hasPermission(String uri, String userType) {
        // 管理员拥有所有权限
        if ("admin".equals(userType)) {
            return true;
        }

        // 企业用户权限
        if ("company".equals(userType)) {
            return uri.startsWith("/api/company/") || 
                   uri.startsWith("/api/job/") ||
                   uri.startsWith("/api/statistics/") ||
                   uri.startsWith("/api/delivery/") ||
                   uri.startsWith("/api/resume/") ||
                   uri.startsWith("/api/upload/") ||
                   uri.startsWith("/api/chat/") ||
                   uri.startsWith("/api/match/") ||
                   uri.startsWith("/api/feedback/submit");
        }

        // 求职者权限
        if ("jobseeker".equals(userType)) {
            return uri.startsWith("/api/jobseeker/") || 
                   uri.startsWith("/api/job/") ||
                   uri.startsWith("/api/resume/") ||
                   uri.startsWith("/api/user/") ||
                   uri.startsWith("/api/job-collect/") ||
                   uri.startsWith("/api/company-collect/") ||
                   uri.startsWith("/api/delivery/") ||
                   uri.startsWith("/api/upload/") ||
                   uri.startsWith("/api/chat/") ||
                   uri.startsWith("/api/ai-chat/") ||
                   uri.startsWith("/api/recommendation/") ||
                   uri.startsWith("/api/feedback/");
        }

        return false;
    }
}