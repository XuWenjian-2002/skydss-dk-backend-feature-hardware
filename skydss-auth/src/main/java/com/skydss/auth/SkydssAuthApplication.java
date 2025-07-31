package com.skydss.auth;

import com.alibaba.druid.spring.boot3.autoconfigure.DruidDataSourceAutoConfigure;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import com.skydss.common.security.annotation.EnableRyFeignClients;

/**
 * 认证授权中心
 * 
 * @author skydss
 */
@EnableRyFeignClients
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class, DruidDataSourceAutoConfigure.class })
public class SkydssAuthApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(SkydssAuthApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  认证授权中心启动成功   ლ(´ڡ`ლ)ﾞ  \n" +
                "            _       _  _      _                    \n" +
                "    ___    | |__   | || |  __| |    ___     ___   \n" +
                "  (_-<    | / /    \\_, | / _` |   (_-<    (_-<   \n" +
                "   /__/_   |_\\_\\   _|__/  \\__,_|   /__/_   /__/_ \n" +
                " _|\"\"\"\"\"|_|\"\"\"\"\"|_| \"\"\"\"|_|\"\"\"\"\"|_|\"\"\"\"\"|_|\"\"\"\"\"|\n"
                );
    }
}
