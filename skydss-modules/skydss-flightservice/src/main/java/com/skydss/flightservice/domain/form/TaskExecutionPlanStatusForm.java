package com.skydss.flightservice.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "任务执行计划状态")
public class TaskExecutionPlanStatusForm {

    @Schema(description = "任务执行计划ID")
    @NotNull(message = "任务执行计划ID不能为空")
    private Integer id;

    @Schema(description = "状态，-1=任务异常、2=执行中、4=已完成、5=已取消")
    @NotNull(message = "状态不能为空")
    @Min(value = -1, message = "状态值不合法")
    @Max(value = 5, message = "状态值不合法")
    private Integer status;

    @Schema(description = "任务未正常完成的原因")
    private String nonCompleteReason;

}