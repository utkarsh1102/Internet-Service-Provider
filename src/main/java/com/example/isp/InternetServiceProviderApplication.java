package com.example.isp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling; // <-- 1. Add this import

@SpringBootApplication
@EnableScheduling // <-- 2. Add this annotation to wake up the background task manager
public class InternetServiceProviderApplication {

	public static void main(String[] args) {
		SpringApplication.run(InternetServiceProviderApplication.class, args);
	}
}