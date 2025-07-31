package com.skydss.common.adapter.config;



import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppConfig {
    private static final Properties props = new Properties();

    static {
        try (InputStream input = AppConfig.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (input == null) {
                throw new RuntimeException("未找到application.properties配置文件");
            }
            props.load(input);
        } catch (IOException e) {
            throw new RuntimeException("加载配置文件失败", e);
        }
    }

    // TDengine 配置（必选）
    public static String getTdengineHost() {
        return requireProp("tdengine.host");
    }

    public static int getTdenginePort() {
        return Integer.parseInt(requireProp("tdengine.port"));
    }

    public static String getTdengineDb() {
        return requireProp("tdengine.db");
    }

    public static String getTdengineUsername() {
        return requireProp("tdengine.username");
    }

    public static String getTdenginePassword() {
        return requireProp("tdengine.password");
    }

    // Kafka 配置（必选）
    public static String getKafkaBootstrapServers() {
        return requireProp("kafka.bootstrap.servers");
    }

    public static String getKafkaUsername() {
        return requireProp("kafka.username");
    }

    public static String getKafkaPassword() {
        return requireProp("kafka.password");
    }

    // 模板路径（可选，默认classpath:templates/）
    public static String getTemplatePath() {
        return props.getProperty("template.path", "classpath:templates/");
    }

    // 辅助方法：获取必选配置（缺失时抛异常）
    private static String requireProp(String key) {
        String value = props.getProperty(key);
        if (value == null) {
            throw new RuntimeException("配置项缺失: " + key);
        }
        return value;
    }
}