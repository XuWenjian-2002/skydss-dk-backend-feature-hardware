package com.skydss.hardware;

import com.skydss.common.security.annotation.EnableCustomConfig;
import com.skydss.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 硬件设施模块
 * @author BigC chenbing@skydss.com
 * @since 2025-06-12
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
public class SkydssHardwareApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(SkydssHardwareApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  硬件设施模块启动成功   ლ(´ڡ`ლ)ﾞ  \n");
    }
}
