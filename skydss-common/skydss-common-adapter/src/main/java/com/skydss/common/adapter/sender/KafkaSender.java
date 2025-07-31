package com.skydss.common.adapter.sender;

import com.skydss.common.adapter.config.AppConfig;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.util.Properties;
@Component
public class KafkaSender {
    private final KafkaTemplate<String, String> kafkaTemplate;

    // 通过构造函数注入（Spring 自动装配）
    public KafkaSender(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * 发送消息（复用Spring管理的KafkaTemplate）
     */
    public void sendMessage(String topic, String key, String message) {
        kafkaTemplate.send(topic, key, message);
    }
}