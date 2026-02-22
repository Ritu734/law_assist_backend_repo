package com.lawassist.app.lawAssistArtifact.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Map any request starting with /images/** to the physical 'uploads' folder
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:uploads/profiles/");
    }
}