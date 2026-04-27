package com.xuyiming.study_blog.config;

import com.xuyiming.study_blog.common.JwtUtil;
import com.xuyiming.study_blog.common.RequireRole;
import com.xuyiming.study_blog.service.RedisService;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;

@Component
public class SecurityInterceptor implements HandlerInterceptor {

    @Autowired
    private RedisService redisService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 跨域 OPTIONS 请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            Method method = handlerMethod.getMethod();

            if (method.isAnnotationPresent(RequireRole.class)) {
                String authHeader = request.getHeader("Authorization");
                if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                    response.setStatus(401);
                    response.getWriter().write("{\"code\": 401, \"msg\": \"请提供有效的认证Token\"}");
                    return false;
                }

                // 提取 JWT 字符串
                String jwtToken = authHeader.substring(7);
                Claims claims = null;
                try {
                    claims = JwtUtil.parseToken(jwtToken);
                } catch (Exception e) {
                    response.setStatus(401);
                    response.getWriter().write("{\"code\": 401, \"msg\": \"Token无效或已过期\"}");
                    return false;
                }

                // 检查黑名单
                if (redisService.hasKey("blacklist:" + jwtToken)) {
                    response.setStatus(401);
                    response.getWriter().write("{\"code\": 401, \"msg\": \"Token已注销，请重新登录\"}");
                    return false;
                }

                // 将用户信息存入请求域
                request.setAttribute("currentUser", claims);

                // 角色验证
                RequireRole requireRole = method.getAnnotation(RequireRole.class);
                String requiredRole = requireRole.value();
                String userRole = (String) claims.get("role");
                if (userRole == null || !userRole.equals(requiredRole)) {
                    response.setStatus(403);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\": 403, \"msg\": \"权限不足，禁止访问\"}");
                    return false;
                }
            }
        }
        return true;
    }
}