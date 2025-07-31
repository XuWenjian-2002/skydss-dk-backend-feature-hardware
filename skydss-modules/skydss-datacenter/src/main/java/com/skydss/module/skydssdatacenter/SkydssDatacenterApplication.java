package com.skydss.module.skydssdatacenter;

import com.skydss.common.security.annotation.EnableCustomConfig;
import com.skydss.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
public class SkydssDatacenterApplication {

    public static void main(String[] args) {
        SpringApplication.run(SkydssDatacenterApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  数据中心模块启动成功   ლ(´ڡ`ლ)ﾞ  \n" +
                "            _       _  _      _                    \n" +
                "    ___    | |__   | || |  __| |    ___     ___   \n" +
                "  (_-<    | / /    \\_, | / _` |   (_-<    (_-<   \n" +
                "   /__/_   |_\\_\\   _|__/  \\__,_|   /__/_   /__/_ \n" +
                " _|\"\"\"\"\"|_|\"\"\"\"\"|_| \"\"\"\"|_|\"\"\"\"\"|_|\"\"\"\"\"|_|\"\"\"\"\"|\n");
    }

}
