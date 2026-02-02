package com.pulse.security.util;

import com.pulse.config.security.Secrets;
import com.pulse.constants.enums.JwtTokenType;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class CookieUtil {

    public Cookie createAccessCookie(String token) {

        Cookie cookie = new Cookie(JwtTokenType.ACCESS_TOKEN.toString(), token);

        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(Secrets.ACCESS_TOKEN_TTL_SECONDS);
        cookie.setAttribute("SameSite", "Strict");

        return cookie;
    }

    public Cookie createRefreshCookie(String token) {

        Cookie cookie = new Cookie(JwtTokenType.REFRESH_TOKEN.toString(), token);

        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(Secrets.REFRESH_TOKEN_TTL_SECONDS);
        cookie.setAttribute("SameSite", "Strict");

        return cookie;
    }

    public Cookie createForgotPasswordCookie(String token) {

        Cookie cookie = new Cookie(JwtTokenType.FORGOT_PASSWORD_TOKEN.toString(), token);

        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(Secrets.FORGOT_PASSWORD_TTL_SECONDS);
        cookie.setAttribute("SameSite", "Strict");

        return cookie;
    }

    public String extractTokenFromCookie(HttpServletRequest request, JwtTokenType tokenType) {
        if (request.getCookies() == null) {
            return null;
        }

        for (Cookie cookie : request.getCookies()) {
            if (tokenType.toString().equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
