package com.example.isp.controller;




import com.example.isp.service.OtpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class OtpController {

    @Autowired
    private OtpService otpService;

    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> request) {
        String email = request.get("email");

        if (email == null || email.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
        }

        boolean isSent = otpService.generateAndSendOtp(email);

        if (isSent) {
            return ResponseEntity.ok(Map.of("message", "OTP Sent Successfully"));
        } else {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to send email"));
        }
    }
}