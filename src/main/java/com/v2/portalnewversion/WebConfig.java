package com.v2.portalnewversion;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final SessionAuthInterceptor sessionAuthInterceptor;

    public WebConfig(SessionAuthInterceptor sessionAuthInterceptor) {
        this.sessionAuthInterceptor = sessionAuthInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(sessionAuthInterceptor)
            .addPathPatterns("/landingPage.html", "/workflow.html", "/api/stories/**")
            .excludePathPatterns(
                "/", 
                "/login.html", 
                "/api/auth/**", 
                "/css/**", 
                "/js/**", 
                "/images/**", 
                "/webjars/**");
    }
}
