package com.skydss.manage.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.skydss.manage.common.BaseQuery;

/**
* 起降场查询
*
* @author yjh 
* @since 2024-08-21
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "起降场查询")
public class AirportQuery extends BaseQuery {
}