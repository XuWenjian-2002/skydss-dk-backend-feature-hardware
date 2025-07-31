package com.skydss.common.adapter.writer;

import com.skydss.common.adapter.mapping.ColumnMapping;
import com.skydss.common.adapter.mapping.TdengineMapping;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import javax.sql.DataSource;
import java.util.Map;

@Component  // Spring 管理的单例Bean
public class TdengineWriter {
    private final JdbcTemplate jdbcTemplate;

    // 通过构造函数注入连接池
    public TdengineWriter(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    /**
     * 动态插入数据（基于XML模板配置）
     */
    public void insertData(TdengineMapping mapping, Map<String, Object> data) throws Exception {
        // 构建插入SQL（动态表名、字段）
        String sql = buildInsertSql(mapping, data);
        jdbcTemplate.update(sql);
    }

    /**
     * 动态构建插入SQL（关键逻辑）
     */
    private String buildInsertSql(TdengineMapping mapping, Map<String, Object> data) {
        String superTable = mapping.getSuperTableName();
        String subTable = "st_" + data.get("sn");  // 子表名由设备SN生成（可从模板配置）
        String timestampField = mapping.getTimestampField();

        // 动态获取字段列表（从XML模板的columns中读取）
        String fields = mapping.getColumns().stream()
                .map(ColumnMapping::getName)
                .reduce((a, b) -> a + ", " + b)
                .orElseThrow(() -> new IllegalArgumentException("未配置业务字段"));

        // 动态获取值列表（按字段顺序填充）
        String values = mapping.getColumns().stream()
                .map(col -> formatValue(data.get(col.getName())))
                .reduce((a, b) -> a + ", " + b)
                .orElseThrow(() -> new IllegalArgumentException("业务字段值缺失"));

        // 最终SQL（使用TDengine超级表自动创建子表语法）
        return String.format(
                "INSERT INTO %s USING %s TAGS('%s') VALUES (%s)",
                subTable, superTable, data.get("sn"), values
        );
    }

    /**
     * 格式化值（处理不同数据类型）
     */
    private String formatValue(Object value) {
        if (value == null) return "NULL";
        if (value instanceof Number) return value.toString();
        if (value instanceof String) return "'" + value.toString().replace("'", "''") + "'";  // 转义单引号
        throw new IllegalArgumentException("不支持的数据类型: " + value.getClass().getName());
    }
}
