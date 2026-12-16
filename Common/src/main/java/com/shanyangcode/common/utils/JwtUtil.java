package com.shanyangcode.common.utils;


import com.shanyangcode.common.constant.CommonConstant;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.security.Key;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Slf4j
public class JwtUtil {
    public static String generate(String userId , long timeout , TimeUnit unit) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + unit.toMillis(timeout));
        System.out.println(expiration);
        return Jwts.builder()
                .setSubject(userId)
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(getSignInkey(), SignatureAlgorithm.HS256 )
                .compact();

    }
    public static Key getSignInkey() {
        byte[] keyBytes = Decoders.BASE64.decode(CommonConstant.TOKEN_SECRET_KEY);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    public static Claims parse(String token){
        if (StringUtils.isEmpty( token)){
            log.warn("解析JWT失败：token为空");
            return null;
        }
        try{
            return Jwts.parserBuilder()
                    .setSigningKey(getSignInkey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        }catch (ExpiredJwtException e){
            log.warn("JWT 已过期：{}", e.getMessage());
            return null;
        }catch (JwtException e){
            log.warn("JWT 签名无效或格式错误：{}", e.getMessage());
            return null;
        }catch (Exception e){
            log.warn("JWT 解析发生未知错误：", e);
            return null;
        }
    }
}
