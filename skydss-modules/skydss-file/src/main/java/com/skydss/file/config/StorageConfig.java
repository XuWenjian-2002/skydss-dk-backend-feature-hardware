package com.skydss.file.config;

import com.skydss.file.service.FastDfsSysFileServiceImpl;
import com.skydss.file.service.ISysFileService;
import com.skydss.file.service.LocalSysFileServiceImpl;
import com.skydss.file.service.MinioSysFileServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StorageConfig {  
  
    @Value("${storage.type}")
    private String storageType;

    @Bean
    @ConditionalOnProperty(name = "storage.type", havingValue = "file", matchIfMissing = true)
    public LocalSysFileServiceImpl localFileStorageService() {
        return new LocalSysFileServiceImpl();
    }

    @Bean
    @ConditionalOnProperty(name = "storage.type", havingValue = "minio")
    public MinioSysFileServiceImpl minioFileStorageService() {
        return new MinioSysFileServiceImpl();
    }

    @Bean
    @ConditionalOnProperty(name = "storage.type", havingValue = "fdfs")
    public FastDfsSysFileServiceImpl ossFileStorageService() {
        return new FastDfsSysFileServiceImpl();
    }
}