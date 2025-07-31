package com.skydss.manage.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.skydss.manage.common.BaseQuery;

/**
* 货物分类查询
*
* @author yjh 
* @since 2024-08-09
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "货物分类查询")
public class CargoCategoryQuery extends BaseQuery {
}