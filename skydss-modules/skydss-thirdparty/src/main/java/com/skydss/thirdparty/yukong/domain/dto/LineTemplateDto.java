package com.skydss.thirdparty.yukong.domain.dto;

import lombok.Data;
import java.util.Date;

/**
 * 航线模板数据传输对象，用于封装航线模板相关属性
 */
@Data
public class LineTemplateDto {
    /**
     * 航线模板编号（唯一标识一个航线模板）
     */
    private int templateId;

    /**
     * 航线模板名称
     */
    private String templateName;

    /**
     * 模板类型:0-普通，1-测绘，2-建模
     */
    private int templateType;

    /**
     * Protobuf格式航线下载地址（可为空）
     */
    private String templatePb;

    /**
     * kmz格式航线下载地址（可为空）
     */
    private String templateKmz;

    /**
     * kml格式航线下载地址（可为空）
     */
    private String templateKml;

    /**
     * 航线缩略图地址（可为空）
     */
    private String templateIcon;

    /**
     * 创建人用户名（可为空）
     */
    private String userName;

    /**
     * 机场编号（可为空）
     */
    private String hangarId;

    /**
     * 航点数量（可为空）
     */
    private int trackCount;

    /**
     * 预估里程，单位：米（可为空）
     */
    private int trackMileage;

    /**
     * 预估时间，单位：秒（可为空）
     */
    private int trackDuration;


    /**
     * 模板创建时间（精确到毫秒）
     */
    private Date createTime;
}
