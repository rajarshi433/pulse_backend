package com.pulse.service.common;

import com.pulse.model.entity.common.User;
import com.pulse.model.entity.common.VerificationOTP;
import com.pulse.repository.common.VerificationOtpRepository;
import com.pulse.security.util.OtpUtil;
import com.pulse.util.LoggerUtil;
import jakarta.mail.MessagingException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class OtpService {

    private final VerificationOtpRepository verificationOtpRepository;
    private final EmailService emailService;

    public OtpService(VerificationOtpRepository verificationOtpRepository, EmailService emailService) {
        this.verificationOtpRepository = verificationOtpRepository;
        this.emailService = emailService;
    }

    @Transactional
    public void sendSignupOtp(String toEmail, User user) throws MessagingException {

        // Rate limiting: Max 3 active OTPs
        long activeOtpCount = verificationOtpRepository.countActiveOtps(toEmail, Instant.now());
        if (activeOtpCount >=3 ) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many OTP requests. Please wait.");
        }

        String otp = OtpUtil.generateOtp();
        String hashedOtp = OtpUtil.hashOtp(otp);

        LoggerUtil.info(OtpService.class, "Inside sendSignupOtp = {}", otp);

        VerificationOTP verificationOTP = new VerificationOTP();
        verificationOTP.setEmail(toEmail);
        verificationOTP.setOtp(hashedOtp);
        verificationOTP.setPurpose("SIGNUP".toUpperCase());
        verificationOTP.setExpiresAt(Instant.now().plusSeconds(300));
        verificationOTP.setUser(user);

        verificationOtpRepository.save(verificationOTP);

        String emailTemplate = """
            <h1>Welcome to Pulse</h1>
            <br/>
            <br/>
            <br/>
            <h3>Hi, %s</h3>
            <p>Your One Time Password is: <p style="letter-spacing: 4px;"> %s </p> </p>
            <p>Do not share this with anybody</p>
        """;

        String emailBody = emailTemplate.formatted(user.getFullName(), otp);

        LoggerUtil.info(OtpService.class, "Inside:: sendSignupOtp:: Before calling SendOtpEmail");

        emailService.SendOtpEmail(toEmail, "Verify Your Account", emailBody);
    }

    @Transactional
    public void verifySignupOtp(String email, String otp) {

        Pageable pageable = PageRequest.of(0, 1);

        VerificationOTP verificationOTP = verificationOtpRepository.findValidOtp(
                email,
                "SIGNUP",
                Instant.now(),
                pageable
        )
                .stream()
                .findFirst()
                .orElseThrow( () ->
                        new ResponseStatusException(HttpStatus.BAD_REQUEST, "OTP expired or invalid")
                );

        if (!OtpUtil.matchOtp(otp, verificationOTP.getOtp())) {
            verificationOTP.setAttempts(verificationOTP.getAttempts() + 1);

            if (verificationOTP.getAttempts() >= 5) {
                verificationOTP.setUsed(true);
            }

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid OTP");
        }

        verificationOTP.setUsed(true);
    }
}
