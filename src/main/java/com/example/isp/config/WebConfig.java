package com.example.isp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // When someone visits "/login", serve "login.html"
        registry.addViewController("/login").setViewName("forward:/login.html");

        // When someone visits "/admin", serve "admin.html"
        registry.addViewController("/admin").setViewName("forward:/admin.html");

        // When someone visits "/customer", serve "customer.html"
        registry.addViewController("/customer").setViewName("forward:/customer.html");

        // Optional: Make the root URL ("/") automatically load your index or login page
        registry.addViewController("/").setViewName("forward:/index.html");
    }
}