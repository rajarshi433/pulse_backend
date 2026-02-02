package com.pulse.security.util;

import com.pulse.config.security.Secrets;
import com.pulse.constants.enums.JwtTokenType;
import com.pulse.util.payload.AccessTokenPayload;
import com.pulse.util.payload.ForgotPasswordTokenPayload;
import com.pulse.util.LoggerUtil;
import com.pulse.util.payload.RefreshTokenPayload;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Component
public class JwtUtil {

    private final SecretKey key = Keys.hmacShaKeyFor(Secrets.JWT_SECRET.getBytes());

    public String generateAccessToken(AccessTokenPayload payload) {

        LoggerUtil.info(JwtUtil.class,
                "Inside:: generateAccessToken: UserId={}, SessionId={}, TokenVersion={}",
                payload.getUserId(), payload.getSessionId(), payload.getTokenVersion());

        return buildToken(
                payload.getUserId().toString(),
                JwtTokenType.ACCESS_TOKEN,
                Secrets.ACCESS_TOKEN_TTL_SECONDS,
                Map.of(
                        "sessionId", payload.getSessionId().toString(),
                        "tokenVersion", payload.getTokenVersion().toString()
                )
        );
    }

    public String generateRefreshToken(RefreshTokenPayload payload) {
        return buildToken(
                payload.getRtId().toString(),
                JwtTokenType.REFRESH_TOKEN,
                Secrets.REFRESH_TOKEN_TTL_SECONDS,
                Map.of("sessionId", payload.getSessionId().toString())
        );
    }

    public String generateForgotPasswordToken(ForgotPasswordTokenPayload payload) {
        return buildToken(
                payload.getUserId().toString(),
                JwtTokenType.FORGOT_PASSWORD_TOKEN,
                Secrets.REFRESH_TOKEN_TTL_SECONDS,
                Map.of("email", payload.getEmail())
        );
    }

    public AccessTokenPayload verifyAccessToken(String token) {

        Claims claims = parseToken(token);

        LoggerUtil.info(JwtUtil.class, "Inside:: JwtUtil:: claims :: {}", claims);

        return new AccessTokenPayload(
                Long.valueOf(claims.getSubject()),
                Long.valueOf(claims.get("sessionId", String.class)),
                Integer.valueOf(claims.get("tokenVersion", String.class))
        );
    }

    public RefreshTokenPayload verifyRefreshToken(String token) {

        Claims claims = parseToken(token);

        return new RefreshTokenPayload(
                UUID.fromString(claims.getSubject()),
                Long.valueOf(claims.get("sessionId", String.class))
        );
    }

    public ForgotPasswordTokenPayload verifyForgotPassword(String token) {

        Claims claims = parseToken(token);

        return new ForgotPasswordTokenPayload(
                Long.valueOf(claims.getSubject()),
                claims.get("email", String.class)
        );
    }

    public Long extractUserId(String token) {
        String userId = Jwts.parserBuilder()
                .setSigningKey(Secrets.JWT_SECRET.getBytes())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();

        return Long.parseLong(userId);
    }

    private String buildToken(
            String subject,
            JwtTokenType tokenType,
            Integer ttlSeconds,
            Map<String, Object> claims
    ) {
        Instant now = Instant.now();

        return Jwts.builder()
                .setSubject(subject)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusSeconds(ttlSeconds)))
                .addClaims(claims)
                .claim("tokenType", tokenType.name())
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    private Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
