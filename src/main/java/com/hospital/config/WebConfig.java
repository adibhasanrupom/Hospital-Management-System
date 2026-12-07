package com.hospital.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // only /admin and /user pages need login, admin login page is open for everyone
        registry.addInterceptor(new LoginInterceptor())
                .addPathPatterns("/admin/**", "/user/**")
                .excludePathPatterns("/admin/login");
    }
}
