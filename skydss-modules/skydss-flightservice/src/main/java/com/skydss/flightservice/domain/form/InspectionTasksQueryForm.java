package com.skydss.flightservice.domain.form;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InspectionTasksQueryForm {

    @Schema(description = "计划执行时间开始范围，格式：yyyy-MM-dd HH:mm")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime planExecTimeStart;

    @Schema(description = "计划执行时间结束范围，格式：yyyy-MM-dd HH:mm")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime planExecTimeEnd;

    @Schema(description = "执行状态，0：执行中；1：已完成（包括正常完成和异常完成的任务）")
    private Integer status;

    @Schema(description = "页码，默认为1")
    private Integer page = 1;

    @Schema(description = "每页显示数量，默认为20")
    private Integer size = 20;

    @Schema(description = "飞行服务名称")
    private String flightServiceTaskName;
}
