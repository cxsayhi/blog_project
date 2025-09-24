//package org.example.interceptor;
//
//import org.example.utils.JwtUtilDeprecated;
//import org.example.utils.ThreadLocalUtil;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.data.redis.core.StringRedisTemplate;
//import org.springframework.data.redis.core.ValueOperations;
//import org.springframework.stereotype.Component;
//import org.springframework.web.servlet.HandlerInterceptor;
//
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import java.util.Map;
//
//@Component
//public class LoginInterceptor implements HandlerInterceptor {
//    @Autowired
//    private StringRedisTemplate stringRedisTemplate;
//
//    @Override
//    public boolean preHandle(HttpServletRequest request,
//                             HttpServletResponse response,
//                             Object handler) throws Exception {
//        // 1. 拿到 Authorization 头
//        String authHeader = request.getHeader("Authorization");
//        if (authHeader == null || authHeader.isBlank()) {
//            response.setStatus(401);
//            return false;
//        }
//
//        // 2. 去掉 "Bearer " 前缀
//        String token;
//        if (authHeader.startsWith("Bearer ")) {
//            token = authHeader.substring(7);
//        } else {
//            token = authHeader;
//        }
//
//        try {
//            // 3. 用纯 token 去 Redis 查一下
//            ValueOperations<String, String> ops = stringRedisTemplate.opsForValue();
//            String redisToken = ops.get(token);
//            if (redisToken == null) {
//                throw new RuntimeException("Token not found in Redis");
//            }
//
//            // 4. 解析 JWT，存入 ThreadLocal
//            Map<String, Object> claims = JwtUtilDeprecated.parseToken(token);
//            ThreadLocalUtil.set(claims);
//            return true;
//
//        } catch (Exception e) {
//            response.setStatus(401);
//            return false;
//        }
//    }
//
//    @Override
//    public void afterCompletion(HttpServletRequest request,
//                                HttpServletResponse response,
//                                Object handler,
//                                Exception ex) throws Exception {
//        ThreadLocalUtil.remove();
//    }
//}
//
