package com.skydss.manage.dto;

import lombok.Data;

@Data
public class StatisticOverview {

    /**
     * 需求提报
     */
    private Integer demandTimes;

    /**
     * 任务筹划
     */
    private Integer missionTimes;

    /**
     * 计划生成
     */
    private Integer planTimes;

    /**
     * 巡检次数
     */
    private Integer inspectionTimes;

    /**
     * 总价次
     */
    private Integer totalFlightSorties;

    /**
     * 总里程
     */
    private Integer totalDistance;

}
