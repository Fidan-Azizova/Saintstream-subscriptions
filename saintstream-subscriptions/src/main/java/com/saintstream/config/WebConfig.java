package com.saintstream.config;

import com.saintstream.security.AuthMiddleware;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthMiddleware authMiddleware;

    public WebConfig(AuthMiddleware authMiddleware) {
        this.authMiddleware = authMiddleware;
    }

    // Qorunan route-lar
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authMiddleware).addPathPatterns(
                "/api/subscriptions/subscribe",
                "/api/subscriptions/my",
                "/api/subscriptions/cancel",
                "/api/users/profile");
    }

    // Frontend başqa portdan sorğu göndərə bilsin
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:3000", "http://localhost:5173")
                .allowedMethods("GET", "POST", "DELETE");
    }
}
