package com.skydss.thirdparty.yukong.domain.dto;

import lombok.Data;

/**
 * 云盒信息传输对象（用于接口响应）
 */
@Data
public class BoxDto {
    /**
     * 云盒SN编号
     */
    private String boxSn;

    /**
     * 云盒别名
     */
    private String boxName;

    /**
     * 云盒版本号
     */
    private String boxVersion;

    /**
     * 启动时间，格式：yyyy-MM-dd hh:mm:ss
     */
    private String startTime;

    /**
     * 云盒在线状态：0离线，1在线
     */
    private int onLine;

    /**
     * 视频服务器地址（用于通过UDP方式接收视频原始数据）
     */
    private String videoServer;

    /**
     * 视频服务器端口（用于通过UDP方式接收视频原始数据）
     */
    private int videoPort;

    /**
     * 最后一次任务编号
     */
    private int lastTaskId;
}