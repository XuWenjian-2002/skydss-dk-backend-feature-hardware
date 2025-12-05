package com.skydss.flightcontrol;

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
public class FlightControlApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(FlightControlApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  飞行控制模块启动成功   ლ(´ڡ`ლ)ﾞ  \n");
    }
}
