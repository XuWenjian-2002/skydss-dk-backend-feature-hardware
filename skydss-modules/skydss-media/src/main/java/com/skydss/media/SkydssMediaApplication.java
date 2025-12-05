package com.skydss.media;

import com.skydss.common.security.annotation.EnableCustomConfig;
import com.skydss.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 媒体资源管理模块
 * @author yuejh
 * @since 2025-08-26
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
public class SkydssMediaApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(SkydssMediaApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  媒体资源管理模块启动成功   ლ(´ڡ`ლ)ﾞ  \n");
    }
}
