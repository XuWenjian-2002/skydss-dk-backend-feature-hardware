package com.skydss.thirdparty.yukong.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "yukong-eapi.http")
public class YukongEapiHttpConfig {
    private String baseUrl;
    private String accessKeyId;
    private String accessKeySecret;
}
