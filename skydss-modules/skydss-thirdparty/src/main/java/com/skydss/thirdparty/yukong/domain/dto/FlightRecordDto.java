package com.skydss.thirdparty.yukong.domain.dto;

import lombok.Data;

/**
 * 飞行记录数据传输对象（DTO）
 * 用于接收飞行历史接口返回的数据，封装一次飞行任务的相关信息
 */
@Data
public class FlightRecordDto {
    /**
     * 任务编号（唯一标识一个飞行任务）
     */
    private int taskId;

    /**
     * 第三方平台编号（可选）
     */
    private String taskOutId;

    /**
     * 云盒编号（该飞行任务所属的设备编号）
     */
    private String boxSn;

    /**
     * 云盒别名（该飞行任务所属设备的名称）
     */
    private String boxName;

    /**
     * 任务名称（用户设置或系统生成的任务名称）
     */
    private String taskName;

    /**
     * 航线模板编号（执行本次飞行所使用的航线模板ID，默认值为0）
     */
    private int templateId;

    /**
     * 照片数量（本次飞行中拍摄的照片总数）
     */
    private String photoCount;

    /**
     * 遥测文件地址（遥测数据文件路径，文件格式见PB定义中的飞行历史描述）
     */
    private String telemetryPath;

    /**
     * 视频文件地址（视频文件路径，视频格式为mp4）
     */
    private String videoPath;

    /**
     * 任务开始时间（格式：yyyy-MM-dd hh:mm:ss）
     */
    private String startTime;

    /**
     * 任务结束时间（格式：yyyy-MM-dd hh:mm:ss）
     */
    private String endTime;

    /**
     * 视频开始时间（时间戳，单位毫秒）
     */
    private Long videoStart;

    /**
     * 视频结束时间（时间戳，单位毫秒）
     */
    private Long videoEnd;

    /**
     * 飞行时长（单位：秒）
     */
    private int flightDuration;

    /**
     * 飞行里程（单位：米）
     */
    private int flightMileage;

    /**
     * 平均速度（单位：米/秒）
     */
    private float aveSpeed;

    /**
     * 最大速度（单位：米/秒）
     */
    private float maxSpeed;
}
