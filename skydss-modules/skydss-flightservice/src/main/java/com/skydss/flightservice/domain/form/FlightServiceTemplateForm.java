package com.skydss.flightservice.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.util.List;

@Data
public class FlightServiceTemplateForm extends AirlineTimeForm {

    @Schema(description = "模板名称")
    @Length(min = 1, max = 100, message = "模板名称长度是1到100字符之间")
    @NotNull(message = "模板名称不能为空")
    private String tempName;

    @Schema(description = "巡检模版编号")
    @Length(min = 1, max = 100, message = "编号长度是1到100字符之间")
    @NotNull(message = "编号不能为空")
    private String tempCode;

    @Schema(description = "巡检目标")
    @Length(min = 1, max = 255, message = "目标长度是1到255字符之间")
    @NotNull(message = "巡检目标不能为空")
    private String tempObjective;

    @Schema(description = "任务模块")
    @NotNull(message = "任务模块不能为空")
    private Integer taskModule;

    @Schema(description = "航点数据")
    private List<TaskAirlinePoint> points;

    @Schema(description = "无人机id")
    @NotNull(message = "无人机id不能为空")
    private Integer droneId;

    @Schema(description = "监督员id")
    private Integer supervisorId;

}
