package com.skydss.thirdparty.yukong.domain.model;

import lombok.Data;

import java.util.List;

/**
 * 航点对象
 */
@Data
public class PointData {
    private final double lng; // 经度
    private final double lat; // 纬度
    private final float height; // 高度（相对起飞点）
    private final float speed; // 速度
    private final List<PointAction> actions; // 动作数组
    private final int flightPathMode; // 航线飞行模式
    private final float dampingDistance; // 转弯半径
    private final int safeGohomeFlag; // 是否为安全返航点
    private final int headingMode; // 偏航模式
    private final float heading; // 航点偏航角
    private final int interestIndex; // 兴趣点下标
    private final int groupIndex; // 组下标
}
