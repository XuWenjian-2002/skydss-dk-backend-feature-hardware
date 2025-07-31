package com.skydss.thirdparty.yukong.domain;

import lombok.Data;

/**
 * 云盒设置信息类（用于配置和管理云盒的各种功能开关）
 */
@Data
public class BoxSettings {
    /**
     * 云盒SN编号（必填）
     */
    private String boxSn;

    /**
     * 云盒名称（可选，最多20个字符）
     */
    private String boxName;

    /**
     * 照片实时回传开关（可选）：0-关闭，1-开启
     */
    private Integer openImgRtp;

    /**
     * 视频包排序开关（可选）：0-关闭，1-开启（排序会增加视频延时）
     */
    private Integer openVideoSort;

    /**
     * 云端视频存储开关（可选）：0-关闭，1-开启
     */
    private Integer openVideoStorage;

    /**
     * 视频自动推流开关（可选）：0-关闭，1-开启
     */
    private Integer videoAutoPush;

    /**
     * 云盒固件自动升级开关（可选）：0-关闭，1-开启
     */
    private Integer autoUpdate;

    /**
     * 云盒与平台失联xx秒后自动返航（可选）
     */
    private Integer lostTime;

    /**
     * 低电量自动返航开关（可选）：0-关闭，1-智能计算，xx-指定的返航电量
     */
    private Integer minHomeBattery;

}
