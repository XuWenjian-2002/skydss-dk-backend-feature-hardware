package com.skydss.thirdparty.yukong.domain.model;

import lombok.Data;

import java.util.List;

/**
 * 航线数据对象
 */
@Data
public class PlanLineData {
    private final int finishedAction; // 结束航线后动作
    private final float maxSpeed; // 最大飞行速度
    private final float autoSpeed; // 自动飞行速度
    private final List<PointData> points; // 航点列表
    private final int loseAction; // 网络失联后动作
    private final int homeHeight; // 返航高度
    private final int isSaveEnergyMode; // 是否开启节能模式
    private final HangarPoint takePoint; // 起飞点机库信息
    private final HangarPoint landPoint; // 降落点机库信息
    private final List<PointData> interests; // 兴趣点列表
//    private final NormalModel normalModel; // 普通建模
//    private final SurroundModel surroundModel; // 环绕建模
    private final PointData takeOffPoint; // 起飞点（仅经纬高）
}
