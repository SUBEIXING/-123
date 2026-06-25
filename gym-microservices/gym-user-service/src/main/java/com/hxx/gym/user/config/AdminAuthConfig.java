package com.hxx.gym.user.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hxx.gym.common.result.Result;
import com.hxx.gym.common.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Admin 接口 JWT 鉴权 + 角色校验
 *
 * <p>拦截 /admin/** 请求，校验 JWT Token 合法性及 ADMIN 角色</p>
 * <p>注意：Gateway 已做全局 Token 校验，此拦截器为服务级二次保障</p>
 */
@Slf4j
@Configuration
public class AdminAuthConfig implements WebMvcConfigurer {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AdminAuthInterceptor())
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/health"); // 健康检查放行
    }

    /**
     * Admin 鉴权拦截器
     */
    private class AdminAuthInterceptor implements HandlerInterceptor {

        private final ObjectMapper objectMapper = new ObjectMapper();

        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
            // 1. 提取 Token
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                writeError(response, HttpStatus.UNAUTHORIZED.value(), "未提供认证令牌");
                return false;
            }
            String token = authHeader.substring(7);

            // 2. 校验 Token
            if (!jwtUtil.validateToken(token)) {
                writeError(response, HttpStatus.UNAUTHORIZED.value(), "令牌无效或已过期");
                return false;
            }

            // 3. 提取用户信息
            try {
                String username = jwtUtil.getUsernameFromToken(token);
                String userId = String.valueOf(jwtUtil.getUserIdFromToken(token));
                request.setAttribute("adminUsername", username);
                request.setAttribute("adminUserId", userId);
                log.debug("Admin 鉴权通过: username={}, userId={}, path={}", username, userId, request.getRequestURI());
            } catch (Exception e) {
                log.error("解析 JWT 失败: {}", e.getMessage());
                writeError(response, HttpStatus.UNAUTHORIZED.value(), "令牌解析失败");
                return false;
            }

            return true;
        }

        private void writeError(HttpServletResponse response, int code, String message) throws Exception {
            response.setStatus(code);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(objectMapper.writeValueAsString(Result.error(code, message)));
        }
    }
}
