package com.skydss.manage.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.skydss.manage.common.BaseQuery;

/**
* 载具表查询
*
* @author yjh 
* @since 2024-08-26
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "载具表查询")
public class CarrierQuery extends BaseQuery {
}