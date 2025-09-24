package org.example.security;

import lombok.extern.slf4j.Slf4j;
import org.example.pojo.User;
import org.example.utils.JwtUtil;
import org.example.utils.ThreadLocalUtil; // 导入 ThreadLocalUtil
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Autowired
    private MyUserDetailsService myUserDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        final String requestTokenHeader = request.getHeader("Authorization");

        String username = null;
        String jwtToken = null;

        // 使用 try-finally 块确保 ThreadLocal 在请求完成后被清理
        try {
            if (requestTokenHeader != null && requestTokenHeader.startsWith("Bearer ")) {
                jwtToken = requestTokenHeader.substring(7);
                try {
                    // 1. 检查 Token 是否在 Redis 中有效 (黑名单/白名单检查)
                    if (!jwtUtil.isTokenValidInRedis(jwtToken)) {
                        logger.warn("JWT Token not found in Redis or already invalidated for request: {}", request.getRequestURI());
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401 Unauthorized
                        return; // 终止过滤器链
                    }

                    // 2. 解析 JWT 并获取用户名
                    username = jwtUtil.getUsernameFromToken(jwtToken);

                } catch (JWTVerificationException e) {
                    logger.warn("JWT Token validation failed for request {}: {}", request.getRequestURI(), e.getMessage());
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401 Unauthorized
                    return; // 终止过滤器链
                } catch (Exception e) {
                    logger.error("Error processing JWT Token for request {}: {}", request.getRequestURI(), e.getMessage(), e);
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401 Unauthorized
                    return; // 终止过滤器链
                }
            } else {
                logger.debug("JWT Token does not begin with Bearer String or is null/empty for request: {}", request.getRequestURI());
            }

            // 只有当用户名不为空且当前 SecurityContext 中没有认证信息时才进行认证
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = this.myUserDetailsService.loadUserByUsername(username);

                // 3. 验证 Token 是否有效 (包括过期时间)
                if (jwtUtil.validateToken(jwtToken, userDetails)) {
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    // 将认证信息设置到 SecurityContext 中，表示用户已认证
                    SecurityContextHolder.getContext().setAuthentication(authentication);

                    // --- NEW: 将用户信息存入 ThreadLocalUtil ---
                    if (userDetails instanceof SecurityUser) {
                        User user = ((SecurityUser) userDetails).getUser(); // 获取原始 User 对象
                        Map<String, Object> userInfoMap = new HashMap<>();
                        // 根据你的业务需求，将 User 对象的哪些字段放入 ThreadLocal
                        userInfoMap.put("id", user.getId());
                        userInfoMap.put("username", user.getUsername());
                        userInfoMap.put("email", user.getEmail());
                        userInfoMap.put("role", user.getRole());
                        // 如果有其他常用信息，也可以放入
                        ThreadLocalUtil.set(userInfoMap);
                        logger.debug("ThreadLocalUtil populated with user info for user: {}", user.getEmail());
                    }
                    // --- END NEW ---
                }
            }
            chain.doFilter(request, response); // 继续过滤器链
        } finally {
            // --- NEW: 清理 ThreadLocalUtil ---
            ThreadLocalUtil.remove();
            logger.debug("ThreadLocalUtil cleared for request.");
            // --- END NEW ---
        }
    }
}