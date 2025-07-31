package com.skydss.modules.monitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import de.codecentric.boot.admin.server.config.EnableAdminServer;

/**
 * 监控中心
 * 
 * @author skydss
 */
@EnableAdminServer
@SpringBootApplication
public class SkydssMonitorApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(SkydssMonitorApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  监控中心启动成功   ლ(´ڡ`ლ)ﾞ  \n" +
                "            _       _  _      _                    \n" +
                "    ___    | |__   | || |  __| |    ___     ___   \n" +
                "  (_-<    | / /    \\_, | / _` |   (_-<    (_-<   \n" +
                "   /__/_   |_\\_\\   _|__/  \\__,_|   /__/_   /__/_ \n" +
                " _|\"\"\"\"\"|_|\"\"\"\"\"|_| \"\"\"\"|_|\"\"\"\"\"|_|\"\"\"\"\"|_|\"\"\"\"\"|\n");
    }
}
