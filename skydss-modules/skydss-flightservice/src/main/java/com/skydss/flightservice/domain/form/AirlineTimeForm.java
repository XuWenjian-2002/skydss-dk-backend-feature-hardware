package com.skydss.flightservice.domain.form;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class AirlineTimeForm {

    @Schema(description = "航线id")
    @NotNull(message = "航线id不能为空")
    private Integer airlineId;

    @Schema(description = "执行策略，2=单次定时，3=重复定时（天），4重复定时（周），5=重复定时（月）")
    @NotNull(message = "执行策略不能为空")
    private Integer executionPolicy;

    /**
     * 执行任务的周几，用逗号分隔，如1,3,5代表周一、三、五；1=周一，7=周日
     */
    @Schema(description = "执行任务的周几")
    private List<Integer> weekDays;

    /**
     * 重复定时（月）执行任务的日期，用逗号分隔，如1,3,5代表每月1日、3日、5日
     */
    @Schema(description = "重复定时（月）执行任务的日期")
    private List<Integer> monthDays;

    /**
     * 执行任务的时间点，用逗号分隔，若按每周几执行则只传时分，如08:00,09:00，若不按每周几执行则需要具体到年月日，如2025-07-15 08:00,2025-07-15 09:00
     */
    @Schema(description = "执行任务的时间点")
    private List<String> timePoints;

    /**
     * 执行日期范围，格式：[开始日期, 结束日期]，元素格式为yyyy-MM-dd（均包含当天），空则不限制日期
     */
    @Schema(description = "执行日期范围数组，格式：[开始日期, 结束日期]，元素格式为yyyy-MM-dd（均包含当天），空则不限制日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private List<LocalDate> executionDateRange;

    /**
     * 单位：m
     */
    @Schema(hidden = true)
    private Double airlineRoundTripDistance;

    /**
     * 单位：分钟
     */
    @Schema(hidden = true)
    private Long droneRoundTripTime;

    /**
     * 计划执行时间点列表
     */
    @Schema(hidden = true)
    private List<LocalDateTime> allPlanExecTimePoints;

    @Schema(hidden = true)
    private String airlineName;

}