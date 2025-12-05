package com.skydss.flightservice.domain.form;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "飞行服务任务查询表单")
public class FlightServiceTaskQueryForm {

    @Schema(description = "飞行服务名称（模糊查询）")
    private String name;

    @Schema(description = "创建时间开始范围，格式：yyyy-MM-dd HH:mm:ss",hidden = true)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTimeStart;

    @Schema(description = "创建时间结束范围，格式：yyyy-MM-dd HH:mm:ss",hidden = true)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTimeEnd;

    @Schema(description = "页码，默认为1")
    private Integer page = 1;

    @Schema(description = "每页显示数量，默认为20")
    private Integer size = 20;
}