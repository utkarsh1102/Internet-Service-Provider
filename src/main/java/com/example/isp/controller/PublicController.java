package com.example.isp.controller;

import com.example.isp.model.Inquiry;
import com.example.isp.repository.InquiryRepository;
import com.example.isp.service.OtpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity; // Import for better responses
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/public")
@CrossOrigin(origins = "*")
public class PublicController {

    @Autowired
    private InquiryRepository inquiryRepository;

    @Autowired
    private OtpService otpService;

    @PostMapping("/submit-inquiry")
    public ResponseEntity<?> submitInquiry(@RequestBody Inquiry inquiry) {

        // 1. VALIDATE OTP FIRST
        // We check the email and the OTP code sent from the frontend
        boolean isValid = otpService.validateOtp(inquiry.getEmail(), inquiry.getOtp());

        if (!isValid) {
            // If invalid, stop here and send error
            return ResponseEntity.badRequest().body("❌ Invalid or Expired OTP. Please try again.");
        }

        // 2. IF VALID, PROCEED TO SAVE
        inquiry.setDate(LocalDateTime.now());

        if (inquiry.getStatus() == null) {
            inquiry.setStatus("New");
        }

        inquiryRepository.save(inquiry);

        // 3. CLEAR OTP (Security Best Practice)
        otpService.clearOtp(inquiry.getEmail());

        System.out.println("New Inquiry Verified & Saved: " + inquiry.getName());

        return ResponseEntity.ok("Request Received! We will call you at " + inquiry.getMobile());
    }
}