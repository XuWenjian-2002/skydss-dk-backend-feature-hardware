package com.skydss.media.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文件详情VO
 * @author yuejh
 * @since 2025-09-01
 */
@Data
@Schema(description = "文件详情展示对象")
public class MediaFileDetailVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "父级ID")
    private Long parentId;

    @Schema(description = "父文件夹名称")
    private String parentFilename;

    @Schema(description = "文件/文件夹名称")
    private String filename;

    @Schema(description = "文件夹标识（0：否，1：是）")
    private Integer folderFlag;

    @Schema(description = "文件大小（字节）")
    private Long fileSize;

    @Schema(description = "文件类型")
    private Integer fileType;

    @Schema(description = "拍摄设备")
    private String shootDevice;

    @Schema(description = "拍摄纬度")
    private Double latitude;

    @Schema(description = "拍摄经度")
    private Double longitude;

    @Schema(description = "拍摄时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime shootTime;

    @Schema(description = "文件预览地址（图片/视频）")
    private String previewUrl;

    @Schema(description = "文件缩略图地址（图片/视频）")
    private String thumbnailUrl;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}