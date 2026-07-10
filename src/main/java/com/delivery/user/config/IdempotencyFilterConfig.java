package com.delivery.user.config;

import com.delivery.user.adapter.in.web.IdempotencyFilter;
import com.delivery.user.adapter.out.persistence.jpa.IdempotencyKeyJpaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration
public class IdempotencyFilterConfig {

    @Bean
    public FilterRegistrationBean<IdempotencyFilter> idempotencyFilter(
            IdempotencyKeyJpaRepository repository, ObjectMapper objectMapper) {
        FilterRegistrationBean<IdempotencyFilter> bean = new FilterRegistrationBean<>();
        bean.setFilter(new IdempotencyFilter(repository, objectMapper));
        bean.addUrlPatterns("/api/v1/users");
        bean.setOrder(Ordered.LOWEST_PRECEDENCE - 1);
        return bean;
    }
}
