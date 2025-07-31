package com.skydss.system.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 公司表查询
*
* @author YLP yanliping@skydss.com
* @since 2025-02-25
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "公司表查询")
public class SysCompanyQuery {

    /**
     * 查询条件
     */
    @Schema(description = "查询条件")
    private String searchValue;

    private Integer page; // 当前页码
    private Integer size; // 每页大小
}