package com.skydss.system.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 日程表查询
*
* @author YLP yanliping@skydss.com
* @since 2024-10-24
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "日程表查询")
public class SysScheduleQuery  {
    private Integer page; // 当前页码
    private Integer size; // 每页大小
}