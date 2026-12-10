package com.cituccs.sims.config;

import com.cituccs.sims.service.FileStorageService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// lets the browser load uploaded photos from http://localhost:8080/uploads/...
@Configuration
public class UploadConfig implements WebMvcConfigurer {

    private final FileStorageService fileStorageService;

    public UploadConfig(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(FileStorageService.URL_PREFIX + "**")
                .addResourceLocations(fileStorageService.getUploadDir().toUri().toString());
    }
}
