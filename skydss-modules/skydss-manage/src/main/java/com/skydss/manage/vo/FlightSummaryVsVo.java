package com.skydss.manage.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class FlightSummaryVsVo implements Serializable {

    /**
     * 开始时间
     */
    private Long startTimeDifference;

    /**
     * 结束时间
     */
    private Long endTimeDifference;

    /**
     * 总时长 单位：次
     */
    private Integer totalMins;

    /**
     * 发货装货人
     */
    private String shipLoadPersonName;

    /**
     *  收货卸货人
     */
    private String receiveUnloadPersonName;

    /**
     * 总架次 单位：次
     */
    private Integer totalTimes;

    /**
     * 总载重 单位：kg
     */
    private BigDecimal totalLoadWeight;

    /**
     * 载具名称
     */
    private String carrierName;

    /**
     * 控制链路方式名称
     */
    private String controlLinkTypeName;
}
