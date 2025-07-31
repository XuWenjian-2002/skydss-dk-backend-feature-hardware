package com.skydss.debugdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SkydssDebugdemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(SkydssDebugdemoApplication.class, args);

		System.out.println("(♥◠‿◠)ﾉﾞ  模拟设备模块启动成功   ლ(´ڡ`ლ)ﾞ  \n" +
				"            _       _  _      _                    \n" +
				"    ___    | |__   | || |  __| |    ___     ___   \n" +
				"  (_-<    | / /    \\_, | / _` |   (_-<    (_-<   \n" +
				"   /__/_   |_\\_\\   _|__/  \\__,_|   /__/_   /__/_ \n" +
				" _|\"\"\"\"\"|_|\"\"\"\"\"|_| \"\"\"\"|_|\"\"\"\"\"|_|\"\"\"\"\"|_|\"\"\"\"\"|\n");
	}

}
