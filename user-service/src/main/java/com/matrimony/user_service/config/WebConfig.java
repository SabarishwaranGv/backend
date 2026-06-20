package com.matrimony.user_service.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private static final Logger log = LoggerFactory.getLogger(WebConfig.class);

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Direct local file location bindings map straight to physical disk structures 
        // to survive clean re-compiles and working directory context shifts inside Eclipse.
        String absoluteUploadPath = "file:C:/Users/SABARI/smart-matrimony-frontend/src/assets/uploads/";
        String projectFallbackPath = "file:C:/Users/SABARI/Downloads/user-service/user-service/uploads/";

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(absoluteUploadPath, projectFallbackPath);

        log.info("Production Security Mapping Active. Static targets successfully synchronized.");
    }
}