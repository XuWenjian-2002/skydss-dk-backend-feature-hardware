package com.skydss.flightservice.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class AirlineTimeForm {

    @Schema(description = "航线id")
    @NotNull(message = "航线id不能为空")
    private Integer airlineId;

    @Schema(description = "频率类型")
    @NotNull(message = "频率类型不能为空")
    @Min(value = 1, message = "频率类型最小值为1")
    @Max(value = 2, message = "频率类型最大值为2")
    private Integer frequencyType;

    @Schema(description = "单次执行的时间")
    private String singleExecuteTime;

    /**
     * 多频任务的周几，用逗号分隔，如1,3,5代表周一、三、五；1=周一，7=周日
     */
    @Schema(description = "多频任务的周几")
    private List<Integer> weekDays;

    /**
     * 多频任务的每日时间，用逗号分隔，如08:00,09:00,10:00
     */
    @Schema(description = "多频任务的每日时间")
    private List<String> timePoints;

    /**
     * 单位：m
     */
    @Schema(hidden = true)
    private Double airlineRoundTripDistance;

}