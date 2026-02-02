package com.pulse.config.security;

public class Secrets {
    public static final String JWT_SECRET = "FETCH FROM APPLICATION PROPERTIES";
    public static final int ACCESS_TOKEN_TTL_SECONDS = 1 * 60; // 5 mins
    public static final int REFRESH_TOKEN_TTL_SECONDS = 2 * 60; // 7 days
    public static final int FORGOT_PASSWORD_TTL_SECONDS = 5 * 60;
    public static final String JOIN_CODE_REQ_HEADER = "X-Join-Code";
    public static final String PATH_PREFIX = "/api/v1";
}
