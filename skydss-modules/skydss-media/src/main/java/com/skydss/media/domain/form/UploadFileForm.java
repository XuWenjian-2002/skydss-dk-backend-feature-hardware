package com.skydss.media.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传表单
 * @author yuejh
 * @since 2025-08-28
 */
@Data
@Schema(description = "文件上传表单")
public class UploadFileForm {

    @Schema(description = "文件夹ID")
    @NotNull(message = "文件夹ID不能为空")
    private Long parentId;

    @Schema(description = "上传文件")
    @NotNull(message = "文件不能为空")
    private MultipartFile file;
}   