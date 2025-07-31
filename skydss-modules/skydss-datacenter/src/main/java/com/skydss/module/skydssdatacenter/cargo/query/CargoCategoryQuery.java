package com.skydss.module.skydssdatacenter.cargo.query;

import com.skydss.module.skydssdatacenter.utils.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 货物分类查询
*
* @author YLP
* @since 1.0.0 2024-08-28
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "货物分类查询")
public class CargoCategoryQuery extends BaseQuery {

    /**
     * 代码
     */
    @Schema(description = "代码")
    private String code;

    /**
     * 层级
     */
    @Schema(description = "层级")
    private Integer grade;

    /**
     * 货类名称
     */
    @Schema(description = "货类名称")
    private String name;

    /**
     * 货类英文名称
     */
    @Schema(description = "货类英文名称")
    private String engName;

    /**
     * 上级分类
     */
    @Schema(description = "上级分类")
    private String parentCode;
}