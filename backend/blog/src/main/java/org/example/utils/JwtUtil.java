package org.example.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;
    @Value("${jwt.expiration}")
    public Long expirationHours;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    public String genToken(Map<String, Object> claims){
        Date expiresAt = new Date(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(expirationHours));

        return JWT.create()
                .withPayload(claims)
                .withExpiresAt(expiresAt)
                .sign(Algorithm.HMAC256(secret));
    }

    /**
     * 解析 JWT Token 获取载荷信息。
     * 此方法会尝试从 Claim 中获取不同类型的值，如果类型不匹配，asType() 方法通常会返回 null。
     * @param token JWT Token 字符串
     * @return 载荷信息 Map
     * @throws JWTVerificationException 如果 Token 无效
     */
    public Map<String, Object> parseToken(String token){
        DecodedJWT decodedJWT = JWT.require(Algorithm.HMAC256(secret))
                .build()
                .verify(token);

        Map<String, Claim> claimsMap = decodedJWT.getClaims();
        Map<String, Object> result = new HashMap<>();

        for (Map.Entry<String, Claim> entry : claimsMap.entrySet()) {
            String key = entry.getKey();
            Claim claim = entry.getValue();

            if (claim.isNull()) {
                result.put(key, null);
            } else {
                // 尝试按常见类型获取，并利用 asType() 在类型不匹配时返回 null 的特性
                // 注意：这里需要你根据实际 JWT 中 claims 的类型来调整优先级
                // 一般来说，如果存储的是数字，会是 Long 或 Double；布尔值是 Boolean；日期是 Date。
                // 否则，通常是 String。
                Boolean asBoolean = claim.asBoolean();
                if (asBoolean != null) {
                    result.put(key, asBoolean);
                    continue;
                }

                Long asLong = claim.asLong();
                if (asLong != null) {
                    result.put(key, asLong);
                    continue;
                }

                Double asDouble = claim.asDouble();
                if (asDouble != null) {
                    result.put(key, asDouble);
                    continue;
                }

                Date asDate = claim.asDate();
                if (asDate != null) {
                    result.put(key, asDate);
                    continue;
                }

                // 如果都不是上述类型，或者 asType 返回 null (表示类型不匹配)，则尝试作为 String
                result.put(key, claim.asString());
            }
        }
        return result;
    }

    public String getUsernameFromToken(String token) {
        Object email = parseToken(token).get("email");
        return (email != null) ? email.toString() : null;
    }

    public Boolean isTokenExpired(String token) {
        try {
            DecodedJWT decodedJWT = JWT.require(Algorithm.HMAC256(secret))
                    .build()
                    .verify(token);
            return decodedJWT.getExpiresAt().before(new Date());
        } catch (JWTVerificationException e) {
            return true;
        }
    }

    public Boolean isTokenValidInRedis(String token) {
        ValueOperations<String, String> ops = stringRedisTemplate.opsForValue();
        String redisToken = ops.get(token);
        return redisToken != null;
    }

    public Boolean validateToken(String token, UserDetails userDetails) {
        final String usernameInToken;
        try {
            usernameInToken = getUsernameFromToken(token);
        } catch (Exception e) {
            return false;
        }

        return (usernameInToken != null && usernameInToken.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
}