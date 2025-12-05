package com.skydss.thirdparty.yukong.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.util.retry.Retry;

import java.time.Duration;

@Configuration
public class WebClientConfig {

    private static final Logger log = LoggerFactory.getLogger(WebClientConfig.class);

    private final YukongEapiHttpConfig config;

    public WebClientConfig(YukongEapiHttpConfig config) {
        this.config = config;
    }

    /**
     * 配置并创建一个WebClient实例
     * 该实例用于构建HTTP请求，并包含错误处理和重试机制
     *
     * @return WebClient实例，用于执行HTTP请求
     */
    @Bean
    public WebClient webClient() {
        // 构建WebClient实例
        return WebClient.builder()
                // 设置基础URL
                .baseUrl(config.getBaseUrl())
                // 设置默认的Content-Type头
                .defaultHeader(HttpHeaders.CONTENT_TYPE, "application/json")
                // 添加请求过滤器，用于处理响应和错误
                .filter((request, next) -> next.exchange(request)
                        // 处理请求中的异常
                        .doOnError(WebClientResponseException.class, e -> {
                            // 记录错误日志，包括状态码和响应体
                            log.error("请求发生异常，状态码: {}, 响应体: {}", e.getStatusCode(), e.getResponseBodyAsString(), e);
                        })
                        // 配置重试策略
                        .retryWhen(Retry.fixedDelay(3, Duration.ofSeconds(1))
                                // 仅当异常为WebClientResponseException时进行重试
                                .filter(e -> e instanceof WebClientResponseException)))
                // 构建WebClient实例
                .build();
    }
}