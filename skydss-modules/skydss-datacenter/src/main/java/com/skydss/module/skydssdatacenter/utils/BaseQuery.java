package com.skydss.module.skydssdatacenter.utils;

import lombok.Data;

@Data
public class BaseQuery {
    private Integer page; // 当前页码
    private Integer size; // 每页大小
}
