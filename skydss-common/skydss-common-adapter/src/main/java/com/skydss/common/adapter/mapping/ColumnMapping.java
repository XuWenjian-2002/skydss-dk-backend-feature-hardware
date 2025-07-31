package com.skydss.common.adapter.mapping;

import lombok.Data;

@Data
public class ColumnMapping {
    private String name; // TDengine字段名
    private String jsonPath; // JSON路径（如"$.attitude_head"）
    private boolean required; // 是否必填字段
//    private  String type;

}
