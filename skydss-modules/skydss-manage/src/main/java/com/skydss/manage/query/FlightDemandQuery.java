package com.skydss.manage.query;

import com.skydss.manage.common.BaseQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class FlightDemandQuery extends BaseQuery {

    /**
     * 是否关联任务 0为否,1为是.
     */
    @Schema
    private Integer isAssociatedMission;

}
