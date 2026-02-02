package com.pulse.security.util;

import org.springframework.security.crypto.bcrypt.BCrypt;

import java.security.SecureRandom;

public class OtpUtil {

    private static final SecureRandom random = new SecureRandom();

    public static String generateOtp() {
        return String.format("%06d", random.nextInt(1_000_000));
    }

    public static String hashOtp(String otp) {
        return BCrypt.hashpw(otp, BCrypt.gensalt());
    }

    public static boolean matchOtp(String rawOtp, String hash) {
        return BCrypt.checkpw(rawOtp, hash);
    }
}
