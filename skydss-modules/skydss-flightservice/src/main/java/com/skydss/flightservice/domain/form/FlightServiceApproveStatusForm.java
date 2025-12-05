package com.skydss.flightservice.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class FlightServiceApproveStatusForm {

    @Schema(description = "飞行服务任务ID")
    @NotNull(message = "飞行服务任务ID不能为空")
    private Integer id;

    @Schema(description = "审批状态，1=草稿、2=待审批、3=已审批")
    @NotNull(message = "审批状态不能为空")
    private Integer approveStatus;
}