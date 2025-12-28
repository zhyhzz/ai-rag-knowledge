package com.dak.tech.app.config;

import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.AsyncSupportConfigurer;
import org.springframework.context.annotation.Configuration;
/**
 * @Title: WebConfig
 * @Author shabadak
 * @Package com.dak.tech.app.config
 * @Date 2025/12/26 2:15
 * @description
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void configureAsyncSupport(AsyncSupportConfigurer configurer) {
        configurer.setDefaultTimeout(5 * 60 * 1000); // 5分钟
    }
}
