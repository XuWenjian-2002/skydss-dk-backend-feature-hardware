package com.skydss.flightservice.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 媒体文件/文件夹表实体类（用于flightservice模块查询）
 * @author skydss
 * @since 2025-11-13
 */
@Data
@TableName("dss_media_file")
public class MediaFileEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（自增），唯一标识
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 父文件夹ID，自关联，顶级文件夹为0
     */
    private Long parentId;

    /**
     * 文件/文件夹名称
     */
    private String filename;

    /**
     * 是否是文件夹，0 否 1 是
     */
    private Integer folderFlag;

    /**
     * 文件类型，1 图片 2视频 3 压缩文件
     */
    private Integer fileType;

    /**
     * 存储路径
     */
    private String storagePath;

    /**
     * 文件大小
     */
    private Long fileSize;

    /**
     * 删除标识，0 否 1 是
     */
    private Integer delFlag;

    /**
     * 拍摄设备
     */
    private String shootDevice;

    /**
     * 拍摄纬度
     */
    private Double latitude;

    /**
     * 拍摄经度
     */
    private Double longitude;

    /**
     * 高度
     */
    private Double height;

    /**
     * 俯仰角
     */
    private Double pitch;

    /**
     * 方向角
     */
    private Double direction;

    /**
     * 拍摄时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime shootTime;

    /**
     * 缩略图存储路径
     */
    private String thumbnailPath;

    /**
     * 任务编号
     */
    private Long taskId;

    /**
     * 视频开始时间
     */
    @TableField("video_start")
    private Long videoStart;

    /**
     * 视频结束时间
     */
    @TableField("video_end")
    private Long videoEnd;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 创建者，执行创建的用户
     */
    @TableField(value = "create_by", fill = FieldFill.INSERT)
    private Long createBy;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 更新者
     */
    @TableField(value = "update_by", fill = FieldFill.INSERT_UPDATE)
    private Long updateBy;
}

