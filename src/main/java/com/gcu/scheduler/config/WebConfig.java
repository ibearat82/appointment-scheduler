package com.gcu.scheduler.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC configuration: registers the logging interceptor for all pages
 * (static files and the health check are skipped).
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /** Logs every page request in and out. */
    private final LoggingInterceptor loggingInterceptor;

    /**
     * Creates the configuration with the logging interceptor (constructor injection).
     *
     * @param loggingInterceptor the request logging interceptor (injected)
     */
    public WebConfig(LoggingInterceptor loggingInterceptor) {
        this.loggingInterceptor = loggingInterceptor;
    }

    /**
     * Registers the logging interceptor for every page except static files and the Actuator endpoints.
     *
     * @param registry Spring MVC's interceptor registry
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loggingInterceptor)
                .excludePathPatterns("/css/**", "/js/**", "/images/**", "/favicon.ico", "/actuator/**");
    }
}
