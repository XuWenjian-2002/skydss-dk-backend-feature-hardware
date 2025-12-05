package com.skydss.media.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

/**
 * 创建文件夹表单
 * @author yuejh
 * @since 2025-08-27
 */
@Data
@Schema(description = "创建文件夹表单")
public class CreateFolderForm {

    @Schema(description = "父级ID，顶级文件夹为0")
    @NotNull(message = "父级ID不能为空")
    private Long parentId;

    @Schema(description = "文件夹名称")
    @NotBlank(message = "文件夹名称不能为空")
    @Length(min = 1, max = 250, message = "文件夹名称长度是1到250字符之间")
    private String folderName;
}