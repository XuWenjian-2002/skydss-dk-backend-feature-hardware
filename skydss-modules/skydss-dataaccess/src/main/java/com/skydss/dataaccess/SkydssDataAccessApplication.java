package com.skydss.dataaccess;

import com.skydss.common.security.annotation.EnableCustomConfig;
import com.skydss.common.security.annotation.EnableRyFeignClients;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.socket.config.annotation.EnableWebSocket;

/**
 * 系统模块
 * 
 * @author skydss
 */
@EnableRyFeignClients
@SpringBootApplication
@ComponentScan({"com.skydss.dataaccess","com.dji.sdk"})
@MapperScan("com.skydss.dataaccess.dji.*.dao")
@EnableScheduling
@EnableWebSocket
@EnableCustomConfig
public class SkydssDataAccessApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(SkydssDataAccessApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  数据接入模块启动成功   ლ(´ڡ`ლ)ﾞ  \n" +
                "            _       _  _      _                    \n" +
                "    ___    | |__   | || |  __| |    ___     ___   \n" +
                "  (_-<    | / /    \\_, | / _` |   (_-<    (_-<   \n" +
                "   /__/_   |_\\_\\   _|__/  \\__,_|   /__/_   /__/_ \n" +
                " _|\"\"\"\"\"|_|\"\"\"\"\"|_| \"\"\"\"|_|\"\"\"\"\"|_|\"\"\"\"\"|_|\"\"\"\"\"|\n");
    }

}
