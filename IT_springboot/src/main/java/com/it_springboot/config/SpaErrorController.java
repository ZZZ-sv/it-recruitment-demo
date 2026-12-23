package com.it_springboot.config;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.IOException;

/**
 * Vue Router history 模式回退：刷新前端子路由时返回 index.html，
 * 而 API / 静态资源 / WebSocket 路径仍保持原本的 404 行为。
 */
@Controller
public class SpaErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Object uri = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        String path = uri == null ? "" : uri.toString();

        if (path.startsWith("/api/") || path.startsWith("/uploads/")
                || path.startsWith("/images/") || path.startsWith("/ws/")
                || path.startsWith("/assets/")) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":404,\"message\":\"Not Found\"}");
            return null;
        }

        response.setStatus(HttpServletResponse.SC_OK);
        return "forward:/index.html";
    }
}
