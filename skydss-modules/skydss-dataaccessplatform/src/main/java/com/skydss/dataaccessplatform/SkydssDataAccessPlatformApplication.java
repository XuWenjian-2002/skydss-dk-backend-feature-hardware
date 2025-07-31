package com.skydss.dataaccessplatform;

import com.skydss.common.security.annotation.EnableCustomConfig;
import com.skydss.common.security.annotation.EnableRyFeignClients;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 系统模块
 * 
 * @author skydss
 */
@EnableRyFeignClients
@SpringBootApplication
@MapperScan({"com.skydss.dataaccessplatform.flision.dao"})
@EnableCustomConfig
public class SkydssDataAccessPlatformApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(SkydssDataAccessPlatformApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  数据接入模块启动成功   ლ(´ڡ`ლ)ﾞ  \n" +
                "            _       _  _      _                    \n" +
                "    ___    | |__   | || |  __| |    ___     ___   \n" +
                "  (_-<    | / /    \\_, | / _` |   (_-<    (_-<   \n" +
                "   /__/_   |_\\_\\   _|__/  \\__,_|   /__/_   /__/_ \n" +
                " _|\"\"\"\"\"|_|\"\"\"\"\"|_| \"\"\"\"|_|\"\"\"\"\"|_|\"\"\"\"\"|_|\"\"\"\"\"|\n");
    }

}
