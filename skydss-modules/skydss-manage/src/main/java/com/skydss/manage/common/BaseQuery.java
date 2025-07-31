package com.skydss.manage.common;

import lombok.Data;

@Data
public class BaseQuery {
    private Integer page; // 当前页码
    private Integer size; // 每页大小
    private String name;
    private String timeSortOrder; // 新增字段

}
