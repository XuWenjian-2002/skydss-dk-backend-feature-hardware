package com.skydss.dataaccessplatform.flision.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
* 1查询
*
* @author yjh 
* @since 2024-11-20
*/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FlisionLiveQuery {
//    @Schema(description = "名臣")
//    private String name;

    @Schema(description = "开始直播时间")
    private Date startTime;

    @Schema(description = "结束直播时间")
    private Date endTime;
}