package com.skydss.job;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.skydss.common.security.annotation.EnableCustomConfig;
import com.skydss.common.security.annotation.EnableRyFeignClients;

/**
 * 定时任务
 * 
 * @author skydss
 */
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
public class SkydssJobApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(SkydssJobApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  定时任务模块启动成功   ლ(´ڡ`ლ)ﾞ  \n" +
                "            _       _  _      _                    \n" +
                "    ___    | |__   | || |  __| |    ___     ___   \n" +
                "  (_-<    | / /    \\_, | / _` |   (_-<    (_-<   \n" +
                "   /__/_   |_\\_\\   _|__/  \\__,_|   /__/_   /__/_ \n" +
                " _|\"\"\"\"\"|_|\"\"\"\"\"|_| \"\"\"\"|_|\"\"\"\"\"|_|\"\"\"\"\"|_|\"\"\"\"\"|\n");
    }
}
