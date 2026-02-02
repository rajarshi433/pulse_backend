package com.pulse.config.api;

import com.pulse.config.security.Secrets;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ApiPrefixConfig {

    @Bean
    public WebMvcConfigurer apiPrefix() {
        return new WebMvcConfigurer() {
            @Override
            public void configurePathMatch(PathMatchConfigurer configurer) {
                configurer.addPathPrefix(Secrets.PATH_PREFIX,
                        c -> c.isAnnotationPresent(RestController.class));
            }
        };
    }
}