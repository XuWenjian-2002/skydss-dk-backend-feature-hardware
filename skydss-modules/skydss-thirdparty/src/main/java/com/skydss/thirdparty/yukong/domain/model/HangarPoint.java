package com.skydss.thirdparty.yukong.domain.model;

import lombok.Data;

/**
 * 机库航点信息（起飞或降落点）
 */
@Data
public class HangarPoint {
    private final String hangarId; // 机库编号
    private final double lng; // 经度
    private final double lat; // 纬度
    private final float height; // 高度
}
