package com.skydss.flightservice.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.flightservice.domain.entity.TaskAirlinePointEntity;
import com.skydss.flightservice.domain.entity.TaskExecutionPlanEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class FlightServiceTaskVO {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    private Integer id;

    @Schema(description = "飞行服务名称")
    private String name;

    @Schema(description = "任务模块，1=巡检模块，2=物流模块")
    private Integer taskModule;

    @Schema(description = "任务模版id，关联任务模板id")
    private Integer tempId;

    @Schema(description = "航线id，关联航线表id")
    private Integer airlineId;

    @Schema(description = "无人机id，执行该任务的无人机id")
    private Integer droneId;

    @Schema(description = "执行策略，2=单次定时，3=重复定时（填），4重复定时（周），5=重复定时（月）")
    private Integer executionPolicy;

    @Schema(description = "多频任务的周几，用逗号分隔，如1,3,5代表")
    private List<Integer> weekDays;

    @Schema(description = "多频任务的每月几号，用逗号分隔，如1,3,5代表")
    private String monthDays;

    @Schema(description = "多频任务的每日时间点，用逗号分隔，如13:00,15:00")
    private List<String> timePoints;

    @Schema(description = "监督员id")
    private Integer supervisorId;

    @Schema(description = "审批状态，1=草稿、2=待审批、3=已审批")
    private Integer approveStatus;

    @Schema(description = "执行状态")
    private Integer status;

    @Schema(description = "执行状态描述")
    private String statusDescription;

    @Schema(description = "创建时间，记录飞行服务创建的时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "创建者，执行创建的用户id")
    private Long createBy;

    @Schema(description = "更新时间，记录飞行服务更新操作发生的时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Schema(description = "更新者，执行最后更新操作的用户id")
    private Long updateBy;

    @Schema(description = "航线名称")
    private String airlineName;

    @Schema(description = "无人机名称")
    private String droneName;

    @Schema(description = "无人机序列号")
    private String droneSn;

    @Schema(description = "任务航点列表")
    private List<TaskAirlinePointEntity> taskAirlinePoints;

    @Schema(description = "航线信息")
    private AirlineVO airline;

    @Schema(description = "下属任务执行计划列表")
    private List<TaskExecutionPlanSimpleVO> taskExecutionPlans;

}
