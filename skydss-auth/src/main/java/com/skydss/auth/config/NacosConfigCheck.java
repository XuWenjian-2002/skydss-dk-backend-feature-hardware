package com.skydss.auth.config;

import com.alibaba.cloud.nacos.NacosConfigManager;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.exception.NacosException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NacosConfigCheck implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(NacosConfigCheck.class);

    @Autowired
    private NacosConfigManager nacosConfigManager;

    @Value("${spring.application.name}")
    private String appName;

    @Value("${spring.profiles.active}")
    private String activeProfile;

    @Value("${spring.cloud.nacos.config.group:DEFAULT_GROUP}")
    private String group;

    @Value("${spring.cloud.nacos.config.file-extension:yml}")
    private String fileExtension;
    @Override
    public void run(String... args) throws Exception {
        log.info("Checking Nacos configuration...");
        ConfigService configService = nacosConfigManager.getConfigService();
        String dataId = appName + "-" + activeProfile + "." + fileExtension;
        String content = null;
        try {
            content = configService.getConfig(dataId, group, 5000);
        } catch (NacosException e) {
            throw new RuntimeException("Failed to get configuration from Nacos", e);
        }

        if (content == null || content.isEmpty()) {
            throw new RuntimeException("Nacos configuration not found for dataId: " + dataId + ", group: " + group);
        }
        log.info("Nacos configuration loaded successfully" );

    }
}
