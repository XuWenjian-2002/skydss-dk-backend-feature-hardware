package com.skydss.flightservice.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.skydss.flightservice.domain.entity.TaskExecutionPlanEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Schema(description = "任务执行计划VO")
public class TaskExecutionPlanSimpleVO {

    @Schema(description = "任务执行计划ID")
    private Integer id;

    @Schema(description = "计划执行时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime planExecTime;

    @Schema(description = "预计执行时长，单位：min")
    private Long estimateExecDuration;

    @Schema(description = "预计结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime estimateEndTime;

    @Schema(description = "执行状态")
    private Integer status;

    @Schema(description = "执行状态描述")
    private String statusDescription;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    @Schema(description = "实际执行时间")
    private LocalDateTime actualExecTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    @Schema(description = "实际结束时间")
    private LocalDateTime actualEndTime;

    @Schema(description = "未执行原因")
    private String nonExecReason;

    @Schema(description = "无人机序列号")
    private String droneSn;

    public TaskExecutionPlanSimpleVO(TaskExecutionPlanEntity entity) {
        BeanUtils.copyProperties(entity, this);
    }

}