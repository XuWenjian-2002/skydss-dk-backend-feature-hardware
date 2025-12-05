package com.skydss.flightservice.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 航点对象
 */
@Data
public class PointData {

    @Schema(description = "经度")
    private double lng;

    @Schema(description = "纬度")
    private double lat;

    @Schema(description = "高度（相对起飞点）")
    private float height;

    @Schema(description = "速度")
    private float speed = 8; // 默认8m/s

    @Schema(description = "动作数组")
    private List<PointAction> actions;

    @Schema(description = "航线飞行模式")
    private int flightPathMode = 1;

    @Schema(description = "转弯半径")
    private float dampingDistance;

    @Schema(description = "是否为安全返航点")
    private int safeGohomeFlag;

    @Schema(description = "偏航模式")
    private int headingMode = 0;

    @Schema(description = "航点偏航角")
    private float heading = 0;

    @Schema(description = "兴趣点下标")
    private int interestIndex = -1;

    @Schema(description = "组下标")
    private int groupIndex;
}
