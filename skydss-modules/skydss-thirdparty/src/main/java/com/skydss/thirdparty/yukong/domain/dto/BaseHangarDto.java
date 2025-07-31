package com.skydss.thirdparty.yukong.domain.dto;

import lombok.Data;

/**
 * 基础机场信息 - 所有机场类型的公共字段
 */
@Data
public class BaseHangarDto {
    private String boxSn; // 云盒编号（可为空）
    private String hangarId; // 机场编号（必填）
    private int hangarType; // 机场类型（必填）
    private String hangarName; // 机场名称（必填）
    private double hangarLng; // 经度（必填）
    private double hangarLat; // 纬度（必填）
    private double secondLng; // 备降点经度（必填）
    private double secondLat; // 备降点纬度（必填）
    private int online; // 在线状态（必填）：0-离线，1-在线

}