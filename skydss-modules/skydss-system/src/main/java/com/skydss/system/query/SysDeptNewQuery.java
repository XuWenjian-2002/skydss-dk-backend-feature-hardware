package com.skydss.system.query;


import com.skydss.system.api.model.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 新部门表查询
*
* @author YLP yanliping@skydss.com
* @since 2025-03-17
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "新部门表查询")
public class SysDeptNewQuery extends BaseQuery {

    private Integer page; // 当前页码
    private Integer size; // 每页大小
}