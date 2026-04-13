package com.campus.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Get absolute path for uploads directory
        String projectDir = System.getProperty("user.dir");
        String uploadPath = "file:" + projectDir + "/uploads/";
        
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadPath);
        
        System.out.println("Static resources served from: " + uploadPath);
    }
}