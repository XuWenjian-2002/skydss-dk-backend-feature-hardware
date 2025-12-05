package com.skydss.flightservice.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.flightservice.domain.form.TaskAirlinePoint;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class FlightServiceTemplateData {

    @Schema(description = "航线id")
    private Integer airlineId;

    @Schema(description = "航线名称")
    private String airlineName;

    /**
     * 执行日期范围，格式：[开始日期, 结束日期]，元素格式为yyyy-MM-dd（均包含当天），空则不限制日期
     */
    @Schema(description = "执行日期范围数组，格式：[开始日期, 结束日期]，元素格式为yyyy-MM-dd（均包含当天），空则不限制日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private List<LocalDate> executionDateRange;

    /**
     * 执行策略，2=单次定时，3=重复定时（天），4重复定时（周），5=重复定时（月）
     */
    @Schema(description = "执行策略，2=单次定时，3=重复定时（填），4重复定时（周），5=重复定时（月）")
    private Integer executionPolicy;

    /**
     * 执行任务的周几，用逗号分隔，如1,3,5代表周一、三、五；1=周一，7=周日
     */
    private List<Integer> weekDays;

    /**
     * 多频任务的每月几号，用逗号分隔，如1,3,5代表
     */
    private List<Integer> monthDays;

    /**
     * 执行任务的时间点，用逗号分隔，若按每周几执行则只传时分，如08:00,09:00，若不按每周几执行则需要具体到年月日，如2025-07-15 08:00,2025-07-15 09:00
     */
    private List<String> timePoints;

    /**
     * 无人机id
     */
    private Integer droneId;

    /**
     * 无人机名称
     */
    private String droneName;

    /**
     * 监督员id
     */
    private Integer supervisorId;

    /**
     * 航点数据
     */
    private List<TaskAirlinePoint> points;

    /**
     * 任务模块
     */
    private Integer taskModule;
}
