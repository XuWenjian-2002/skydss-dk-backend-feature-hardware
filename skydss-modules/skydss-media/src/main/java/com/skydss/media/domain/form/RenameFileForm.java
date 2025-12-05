package com.skydss.media.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

/**
 * 文件/文件夹重命名表单
 * @author yuejh
 * @since 2025-08-30
 */
@Data
@Schema(description = "文件/文件夹重命名表单")
public class RenameFileForm {

    @Schema(description = "文件/文件夹ID")
    @NotNull(message = "ID不能为空")
    private Long id;

    @Schema(description = "新名称")
    @NotBlank(message = "新名称不能为空")
    @Length(min = 1, max = 250, message = "新名称长度是1到250字符之间")
    private String newFilename;
}