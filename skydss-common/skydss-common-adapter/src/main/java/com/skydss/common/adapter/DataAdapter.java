package com.skydss.common.adapter;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import com.skydss.common.adapter.mapping.ColumnMapping;
import com.skydss.common.adapter.mapping.TdengineMapping;
import com.skydss.common.adapter.parser.CachedXmlMappingParser;
import com.skydss.common.adapter.sender.KafkaSender;
import com.skydss.common.adapter.writer.TdengineWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class DataAdapter {
    private static final Logger log = LoggerFactory.getLogger(DataAdapter.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    // 注入单例KafkaSender（替代手动创建）
    @Autowired
    private KafkaSender kafkaSender;
    // 新增：注入 TdengineWriter（关键修复）
    @Autowired
    private TdengineWriter tdengineWriter;
    /**
     * 核心处理方法（对外提供）
     * @param jsonStr 原始JSON数据
     * @param templateName 模板名称（不带.xml后缀）
     */
    public void process(String jsonStr, String templateName) throws Exception {
        // 1. 入参校验
        validateInput(jsonStr, templateName);

        // 2. 解析模板（带缓存）
        TdengineMapping mapping = CachedXmlMappingParser.parse(templateName);

        // 3. 解析原始JSON
        Object jsonObject = JsonPath.parse(jsonStr).read("$");

        // 4. 时间戳转换（秒→毫秒）
        long timestampMs = convertTimestamp(jsonObject);

        // 5. 构建TDengine数据
        Map<String, Object> tdengineData = buildTdengineData(jsonObject, mapping, timestampMs);

        // 6. 写入TDengine
        writeToTdengine(mapping, tdengineData);

        // 7. 发送Kafka消息
        sendToKafka(jsonObject, mapping, tdengineData.get("sn").toString());
    }

    private void validateInput(String jsonStr, String templateName) {
        if (jsonStr == null || jsonStr.isEmpty()) {
            throw new IllegalArgumentException("原始JSON数据不能为空");
        }
        if (templateName == null || templateName.isEmpty()) {
            throw new IllegalArgumentException("模板名称不能为空");
        }
    }

    private long convertTimestamp(Object jsonObject) {
        Integer rawTimestamp = JsonPath.read(jsonObject, "$.activation_time");
        if (rawTimestamp == null) {
            throw new IllegalArgumentException("JSON中缺失时间戳字段activation_time");
        }
        return rawTimestamp * 1000L;
    }

    private Map<String, Object> buildTdengineData(Object jsonObject, TdengineMapping mapping, long timestampMs) {
        Map<String, Object> data = new HashMap<>();
        // 填充业务字段
        for (ColumnMapping column : mapping.getColumns()) {
            Object value = JsonPath.read(jsonObject, column.getJsonPath());
            if (value == null && column.isRequired()) {
                throw new IllegalArgumentException("JSON中缺失必填字段：" + column.getJsonPath());
            }
            data.put(column.getName(), value);
        }
        // 填充时间戳和设备SN
        data.put(mapping.getTimestampField(), timestampMs);
        String sn = JsonPath.read(jsonObject, "$.battery.batteries[0].sn"); // 从模板或JSON路径配置中获取
        if (sn == null) {
            throw new IllegalArgumentException("JSON中缺失设备SN字段");
        }
        data.put("sn", sn);
        return data;
    }

    private void writeToTdengine(TdengineMapping mapping, Map<String, Object> tdengineData) throws Exception {
        // 1. 字段必填校验（基于XML模板的required属性）
        for (ColumnMapping column : mapping.getColumns()) {
            if (column.isRequired() && tdengineData.get(column.getName()) == null) {
                throw new IllegalArgumentException("必填字段[" + column.getName() + "]缺失");
            }
        }
        // 2. 写入重试逻辑（可配置重试次数）
        int maxRetries = 3;
        for (int retry = 0; retry < maxRetries; retry++) {
            try {
                tdengineWriter.insertData(mapping, tdengineData);
                log.info("TDengine写入成功 | 子表: st_{} | 时间戳: {}",
                        tdengineData.get("sn"), tdengineData.get(mapping.getTimestampField()));
                return;  // 成功则退出循环
            } catch (Exception e) {
                if (retry == maxRetries - 1) {
                    log.error("TDengine写入失败（已重试{}次） | 数据: {}", maxRetries, tdengineData, e);
                    throw new RuntimeException("TDengine写入最终失败", e);
                }
                log.warn("TDengine写入失败（重试{}次） | 数据: {}", retry + 1, tdengineData, e);
                try {
                    Thread.sleep(1000);  // 重试间隔
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    private void sendToKafka(Object jsonObject, TdengineMapping mapping, String sn) throws Exception {
        // 配置校验：提前检查核心配置是否有效
        if (mapping.getKafkaTopic() == null || mapping.getKafkaTopic().isEmpty()) {
            log.error("Kafka topic未配置，跳过消息发送");
            return;
        }
        if (mapping.getKafkaKey() == null || mapping.getKafkaKey().isEmpty()) {
            log.warn("Kafka key未配置，将使用设备SN[{}]作为key", sn);
            mapping.setKafkaKey(sn);  // 兜底方案：使用设备SN作为key
        }
        if (mapping.getKafkaFields() == null || mapping.getKafkaFields().isEmpty()) {
            log.info("模板未配置Kafka字段，跳过消息发送");
            return;
        }
        // 配置校验（已通过Spring Validation提前拦截，此处简化）
        if (mapping.getKafkaFields().isEmpty()) {
            log.info("模板未配置Kafka字段，跳过消息发送");
            return;
        }

        // 构建消息（保留之前的优化逻辑）
        Map<String, Object> kafkaMessage = new LinkedHashMap<>();  // 保持字段顺序
        for (String field : mapping.getKafkaFields()) {
            try {
                String jsonPath = mapping.getKafkaFieldPath(field);
                if (jsonPath == null || jsonPath.isEmpty()) {
                    log.warn("字段[{}]的JSON路径未配置，跳过该字段", field);
                    continue;
                }

                Object value = JsonPath.read(jsonObject, jsonPath);
                if (value == null) {
                    log.debug("字段[{}]在路径[{}]下未获取到值，可能为空", field, jsonPath);
                }
                kafkaMessage.put(field, value);  // 保留空值（根据业务需求可改为过滤）
            } catch (Exception e) {
                log.error("读取字段[{}]（路径：{}）时发生异常，跳过该字段", field, mapping.getKafkaFieldPath(field), e);
            }
        }

        // 消息空校验（根据业务需求决定是否发送空消息）
        if (kafkaMessage.isEmpty()) {
            log.warn("构建的Kafka消息内容为空，跳过发送");
            return;
        }

        // 发送消息（直接使用注入的单例）
        try {
            String messageJson = objectMapper.writeValueAsString(kafkaMessage);
            kafkaSender.sendMessage(mapping.getKafkaTopic(), mapping.getKafkaKey(), messageJson);
            log.info("Kafka消息发送成功 | Topic: {} | Key: {} | 内容: {}",
                    mapping.getKafkaTopic(), mapping.getKafkaKey(), messageJson);
        } catch (JsonProcessingException e) {
            log.error("消息序列化失败，原始内容：{}", kafkaMessage, e);
        } catch (Exception e) {
            log.error("Kafka消息发送失败 | Topic: {} | Key: {}",
                    mapping.getKafkaTopic(), mapping.getKafkaKey(), e);
        }
    }
}