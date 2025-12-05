package com.skydss.media.domain.form;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

/**
 * 任务文件上传表单
 * @author yuejh
 * @since 2025-08-28
 */
@Data
@Schema(description = "文件上传表单")
public class UploadTaskFileForm {

    @Schema(description = "任务编号")
    @NotNull(message = "任务编号不能为空")
    private Long taskId;

    @Schema(description = "经度")
    private Double longitude;

    @Schema(description = "纬度")
    private Double latitude;

    @Schema(description = "高度")
    private Double height;

    @Schema(description = "俯仰角")
    private Double pitch;

    @Schema(description = "方向角")
    private Double direction;

    @Schema(description = "文件类型")
    private Integer type;

    @Schema(description = "拍摄时间，格式：yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime shootTime;

    @Schema(description = "上传文件")
    @NotNull(message = "文件不能为空")
    private MultipartFile file;

}   