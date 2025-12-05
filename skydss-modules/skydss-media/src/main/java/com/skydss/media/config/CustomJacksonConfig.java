package com.skydss.media.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

/**
 * 自定义Jackson配置，覆盖Long类型序列化规则
 */
@Configuration
public class CustomJacksonConfig {

    /**
     * 注册自定义模块，不再将Long类型序列化为String类型
     */
    @Bean
    @Primary // 定义自己的ObjectMapper，添加@Primary确保优先级
    public ObjectMapper customObjectMapper(Jackson2ObjectMapperBuilder builder) {
        // 基于Jackson2ObjectMapperBuilder创建ObjectMapper
        ObjectMapper objectMapper = builder.createXmlMapper(false).build();
        return objectMapper;
    }
}