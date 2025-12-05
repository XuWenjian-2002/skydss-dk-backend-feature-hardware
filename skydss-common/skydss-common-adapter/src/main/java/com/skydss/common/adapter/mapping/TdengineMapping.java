package com.skydss.common.adapter.mapping;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class TdengineMapping {

    // 超级表信息（保留原有字段）
    @NotBlank(message = "超级表名不能为空")
    private String superTableName;

    @NotBlank(message = "时间戳字段名不能为空")
    private String timestampField;

    // Kafka 配置（新增校验注解）
    @NotBlank(message = "Kafka topic不能为空")
    private String kafkaTopic;

    @NotBlank(message = "Kafka key不能为空")
    private String kafkaKey;

    @NotNull(message = "Kafka字段列表不能为空")
    private List<String> kafkaFields;

    @NotNull(message = "Kafka字段路径映射不能为空")
    private Map<String, String> kafkaFieldPaths;

    // 其他原有字段（如业务列映射等）
    @Valid  // 级联校验嵌套对象
    private List<ColumnMapping> columns;

    /**
     * 根据字段名获取对应的 JSON 路径
     * @param field Kafka字段名
     * @return 对应的 JSON 路径（可能为 null）
     */
    public String getKafkaFieldPath(String field) {
        return kafkaFieldPaths != null ? kafkaFieldPaths.get(field) : null;
    }
}