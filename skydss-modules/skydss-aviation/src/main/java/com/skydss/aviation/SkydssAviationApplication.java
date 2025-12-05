package com.skydss.aviation;

import com.skydss.common.security.annotation.EnableCustomConfig;
import com.skydss.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 航空航线模块
 * @author yuejh
 * @since 2025-06-23
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
public class SkydssAviationApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(SkydssAviationApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  航空航线模块启动成功   ლ(´ڡ`ლ)ﾞ  \n");
    }
}
