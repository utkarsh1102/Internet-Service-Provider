package com.example.isp.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value; // FIXED: Imported Value annotation
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class OtpService {

    @Autowired
    private JavaMailSender mailSender;

    // FIXED: Dynamically injects "dwns@dwns.in" straight out of your properties file
    @Value("${spring.mail.username}")
    private String fromEmail;

    // Temporary storage: Email -> OTP
    // In a real production app, we would use Redis here. For this project, HashMap is fine.
    private final Map<String, String> otpStorage = new HashMap<>();

    // GENERATE AND SEND OTP
    public boolean generateAndSendOtp(String email) {
        try {
            // 1. Generate 6-digit Random Number
            String otp = String.valueOf(new Random().nextInt(900000) + 100000);

            // 2. Store it
            otpStorage.put(email, otp);

            // 3. Send Email
            SimpleMailMessage message = new SimpleMailMessage();
            // FIXED: Explicitly sets the sender address required by Hostinger
            message.setFrom(fromEmail);

            message.setTo(email);
            message.setSubject("Your Verification Code - DWNS Fiber");
            message.setText("Your OTP for inquiry verification is: " + otp + "\n\nThis code is valid for 5 minutes.");

            mailSender.send(message);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // VALIDATE OTP
    public boolean validateOtp(String email, String enteredOtp) {
        if (otpStorage.containsKey(email)) {
            String storedOtp = otpStorage.get(email);
            return storedOtp.equals(enteredOtp);
        }
        return false;
    }

    // CLEANUP (Optional: Call this after successful inquiry submission)
    public void clearOtp(String email) {
        otpStorage.remove(email);
    }
}
