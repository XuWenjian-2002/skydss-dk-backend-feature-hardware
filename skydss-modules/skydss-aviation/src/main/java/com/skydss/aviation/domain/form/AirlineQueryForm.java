package com.skydss.aviation.domain.form;

import com.skydss.system.api.model.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 航线添加表单
 *
 * @author yjh
 * @since 2025-06-24
 */
@Data
public class AirlineQueryForm extends BaseQuery {

    @Schema(description = "名称")
    private String name;

    @Schema(description = "状态（1正常 0停用）")
    private Integer status;

}
