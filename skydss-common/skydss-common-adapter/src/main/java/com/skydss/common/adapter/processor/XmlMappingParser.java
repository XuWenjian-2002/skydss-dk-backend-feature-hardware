package com.skydss.common.adapter.processor;


import com.skydss.common.adapter.mapping.ColumnMapping;
import com.skydss.common.adapter.mapping.TdengineMapping;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.dom4j.Element;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;

import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ConstraintViolation;
import java.io.File;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.*;

public class XmlMappingParser {

    /**
     * 解析XML模板文件为TdengineMapping对象
     * @param xmlPath XML文件路径（支持classpath:前缀）
     */
    public static TdengineMapping parse(String xmlPath) throws Exception {
        // 1. 解析文件路径（支持classpath）
        File xmlFile = resolveXmlFile(xmlPath);

        // 2. 使用DOM4J解析XML
        SAXReader reader = new SAXReader();
        Document document = reader.read(xmlFile);
        Element root = document.getRootElement();

        // 3. 解析超级表信息
        Element superTableElem = root.element("super-table");
        TdengineMapping mapping = new TdengineMapping();
        mapping.setSuperTableName(superTableElem.attributeValue("name"));
        mapping.setTimestampField(superTableElem.attributeValue("timestamp-field"));

        // 4. 解析业务字段列表
        List<ColumnMapping> columns = new ArrayList<>();
        for (Object obj : superTableElem.elements("column")) {
            Element columnElem = (Element) obj;
            ColumnMapping column = new ColumnMapping();
            column.setName(columnElem.attributeValue("name"));
            column.setJsonPath(columnElem.attributeValue("json-path"));
            column.setRequired(Boolean.parseBoolean(columnElem.attributeValue("required", "false")));
            columns.add(column);
        }
        mapping.setColumns(columns);
        // 4. 解析Kafka配置
        // 5. 解析 Kafka 配置
        Element kafkaConfigElem = root.element("kafka-config");
        if (kafkaConfigElem != null) {
            mapping.setKafkaTopic(kafkaConfigElem.elementText("topic"));
            mapping.setKafkaKey(kafkaConfigElem.elementText("key"));

            List<String> kafkaFields = new ArrayList<>();
            Map<String, String> kafkaFieldPaths = new HashMap<>();
            Element fieldsElem = kafkaConfigElem.element("fields");
            if (fieldsElem != null) {
                for (Object obj : fieldsElem.elements("field")) {
                    Element fieldElem = (Element) obj;
                    String fieldName = fieldElem.attributeValue("name");
                    String jsonPath = fieldElem.attributeValue("json-path");
                    kafkaFields.add(fieldName);
                    kafkaFieldPaths.put(fieldName, jsonPath);
                }
            }
            mapping.setKafkaFields(kafkaFields);
            mapping.setKafkaFieldPaths(kafkaFieldPaths);
        }
        // 暂时移除数据校验
//        // 1. 获取JSR-303的Validator实例
//        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
//
//        // 2. 校验对象（返回ConstraintViolation集合）
//        Set<ConstraintViolation<TdengineMapping>> violations = validator.validate(mapping);
//
//        // 3. 处理校验失败的情况
//        if (!violations.isEmpty()) {
//            StringBuilder errorMsg = new StringBuilder("模板配置校验失败：");
//            for (ConstraintViolation<TdengineMapping> violation : violations) {
//                // 获取字段名（如"kafkaTopic"）和错误消息（如"Kafka topic不能为空"）
//                errorMsg.append(violation.getPropertyPath()).append(" - ").append(violation.getMessage()).append("; ");
//            }
//            throw new IllegalArgumentException(errorMsg.toString());
//        }

        return mapping;
    }

    /**
     * 解析XML文件路径（支持classpath:前缀）
     */
    private static File resolveXmlFile(String xmlPath) throws URISyntaxException {
        if (xmlPath.startsWith("classpath:")) {
            String resourcePath = xmlPath.substring("classpath:".length());
            URL resourceUrl = XmlMappingParser.class.getClassLoader().getResource(resourcePath);
            if (resourceUrl == null) {
                throw new IllegalArgumentException("类路径下未找到资源: " + resourcePath);
            }
            return new File(resourceUrl.toURI());
        } else {
            return new File(xmlPath);
        }
    }
}