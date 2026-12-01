package com.as.ky.omniscient.common.utils.configUtils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
/**
 * @ClassName JwtUtil
 * @Description TODO JWT 工具类, 创建 token 并验证
 * @Author ***shenjinwen***
 * @Date 2025/12/28
 * @Version 1.0
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpiration;

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    /**
     * 生成 短效Token
     */
    public String generateAccessToken(String username) {
        return Jwts.builder()
                .setSubject(username) // 设置主题（用户名）
                .setIssuedAt(new Date()) // 签发时间
                .setExpiration(new Date(System.currentTimeMillis() + accessTokenExpiration)) // 过期时间
                .signWith(SignatureAlgorithm.HS256, secretKey) // 签名算法
                .compact();
    }


    /**
     * 生成 长效Token
     */
    public String generateRefreshToken(String username) {
        return Jwts.builder()
                .setSubject(username) // 设置主题（用户名）
                .setIssuedAt(new Date()) // 签发时间
                .setExpiration(new Date(System.currentTimeMillis() + refreshTokenExpiration)) // 过期时间
                .signWith(SignatureAlgorithm.HS256, secretKey) // 签名算法
                .compact();
    }

    /**
     * 验证 Token 是否有效
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(secretKey).parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 从 Token 中获取用户名
     */
    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(secretKey)
                .parseClaimsJws(token)
                .getBody();
        return claims.getSubject();
    }
}
