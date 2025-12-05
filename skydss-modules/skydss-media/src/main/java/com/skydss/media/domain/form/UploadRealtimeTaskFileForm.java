package com.skydss.media.domain.form;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

/**
 * 上传实时任务文件表单（照片/视频）
 * @author skydss
 * @since 2025-11-13
 */
@Data
@Schema(description = "上传实时任务文件表单")
public class UploadRealtimeTaskFileForm {

    @Schema(description = "无人机SN码（dss_drone表中的SN号）")
    @NotBlank(message = "无人机SN码不能为空")
    private String boxSn;

    @Schema(description = "任务开始时间，格式：yyyy-MM-dd HH:mm:ss")
    @NotNull(message = "任务开始时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Schema(description = "任务结束时间，格式：yyyy-MM-dd HH:mm:ss（可选，任务中途调用时可为空）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @Schema(description = "媒体类型，1=图片，3=视频")
    @NotNull(message = "媒体类型不能为空")
    private Integer mediaType;

    @Schema(description = "经度")
    @NotNull(message = "经度不能为空")
    private Double lng;

    @Schema(description = "纬度")
    @NotNull(message = "纬度不能为空")
    private Double lat;

    @Schema(description = "高度（相对高度）")
    @NotNull(message = "高度不能为空")
    private Integer height;

    @Schema(description = "上传文件（照片或视频）")
    @NotNull(message = "文件不能为空")
    private MultipartFile file;

    @Schema(description = "文件大小（单位：字节）")
    private Long fileSize;

    @Schema(description = "文件MD5值（32位）")
    private String fileMd5;

    @Schema(description = "图片/视频地址")
    private String imgUrl;

    @Schema(description = "图片/视频拍摄时间，格式：yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timeStamp;

    @Schema(description = "视频开始时间（仅视频时有效）")
    private Long videoStart;

    @Schema(description = "视频结束时间（仅视频时有效）")
    private Long videoEnd;
}
