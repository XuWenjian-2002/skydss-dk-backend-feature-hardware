package com.skydss.flightservice.domain.form;

import com.skydss.system.api.model.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class InspectionQueryForm extends BaseQuery {

    @Schema(description = "名称")
    private String name;

    @Schema(description = "状态（1正常 0停用）")
    private Integer status;

}
