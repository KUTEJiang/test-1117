package com.example.photos.config;

import com.example.photos.filter.AntiHotlinkFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Bean
    public FilterRegistrationBean<AntiHotlinkFilter> antiHotlinkFilter(AppProperties properties) {
        FilterRegistrationBean<AntiHotlinkFilter> bean = new FilterRegistrationBean<>();
        bean.setFilter(new AntiHotlinkFilter(properties));
        bean.addUrlPatterns("/files/*");
        bean.setOrder(1);
        return bean;
    }
}
