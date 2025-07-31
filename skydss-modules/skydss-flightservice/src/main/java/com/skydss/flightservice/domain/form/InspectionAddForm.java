package com.skydss.flightservice.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class InspectionAddForm {

    @Schema(description = "名称")
    @Length(min = 1, max = 100, message = "名称长度是1到100字符之间")
    @NotNull(message = "名称不能为空")
    private String name;

    @Schema(description = "巡检模版编号")
    @Length(min = 1, max = 100, message = "编号长度是1到100字符之间")
    @NotNull(message = "编号不能为空")
    private String code;

    @Schema(description = "巡检目标")
    @Length(min = 1, max = 255, message = "目标长度是1到255字符之间")
    @NotNull(message = "巡检目标不能为空")
    private String objective;
}
