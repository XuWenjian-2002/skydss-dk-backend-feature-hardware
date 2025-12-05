package com.skydss.flightcontrol.domain.vo;

import lombok.Builder;
import lombok.Data;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-08-05
 */
@Data
@Builder
public class DroneLocationVO {

    /**
     * 经度
     */
    private Double longitude;

    /**
     * 纬度
     */
    private Double latitude;

    /**
     * 绝对高度(海拔高)
     */
    private Double absoluteHeight;

    /**
     * 相对起飞点高度
     */
    private Double relativeHeight;
}
