package com.skydss.manage.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.skydss.manage.common.BaseQuery;

/**
* 控制链路方式 4G □ 5G □无线电公用波段 □卫星通信 □ 微波通信 □ 其他查询
*
* @author yjh 
* @since 2024-08-26
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "控制链路方式 4G □ 5G □无线电公用波段 □卫星通信 □ 微波通信 □ 其他查询")
public class ControlLinkTypeQuery extends BaseQuery {
}