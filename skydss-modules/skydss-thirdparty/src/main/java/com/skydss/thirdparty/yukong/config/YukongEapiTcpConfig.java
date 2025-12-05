package com.skydss.thirdparty.yukong.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "yukong-eapi.tcp")
public class YukongEapiTcpConfig {
    private String serverIp;
    private int serverPort;
    private String heartbeatInterval;
}
