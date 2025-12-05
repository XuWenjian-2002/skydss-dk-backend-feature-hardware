package com.skydss.flightservice.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 航线数据对象
 */
@Data
public class PlanLineData {

    @Schema(description = "结束航线后动作")
    private int finishedAction = 1; // 默认值1：返航

    @Schema(description = "最大飞行速度")
    private float maxSpeed = 15; // 默认值15

    @Schema(description = "自动飞行速度")
    private float autoSpeed = 8; // 默认值8

    @Schema(description = "航点列表")
    private List<PointData> points;

    @Schema(description = "网络失联后动作")
    private int loseAction = 0; // 默认值0：返回HOME点

    @Schema(description = "返航高度")
    private int homeHeight = 120; // 默认值120

    @Schema(description = "是否开启节能模式")
    private int isSaveEnergyMode = 0; // 默认值0：不是

    @Schema(description = "起飞点机库信息")
    private HangarPoint takePoint;

    @Schema(description = "降落点机库信息")
    private HangarPoint landPoint;

    @Schema(description = "兴趣点列表")
    private List<PointData> interests;

//    private NormalModel normalModel; // 普通建模

//    private SurroundModel surroundModel; // 环绕建模

    @Schema(description = "起飞点")
    private TakeOffPoint takeOffPoint;
}
