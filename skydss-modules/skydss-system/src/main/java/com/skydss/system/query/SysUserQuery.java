package com.skydss.system.query;


import com.skydss.system.api.model.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 用户查询
*
* @author YLP yanliping@skydss.com
* @since 2025-03-17
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "用户查询")
public class SysUserQuery extends BaseQuery {

    private Integer page; // 当前页码
    private Integer size; // 每页大小
    private String orgDeptId; // 组织机构id
    private String keyword; //  关键字
}