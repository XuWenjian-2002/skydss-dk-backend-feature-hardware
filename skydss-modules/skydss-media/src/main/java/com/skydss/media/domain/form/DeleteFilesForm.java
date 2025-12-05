package com.skydss.media.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

/**
 * 批量删除文件/文件夹表单
 * @author yuejh
 * @since 2025-08-30
 */
@Data
@Schema(description = "批量删除文件/文件夹表单")
public class DeleteFilesForm {

    @Schema(description = "需要删除的文件/文件夹ID列表")
    @NotEmpty(message = "ID列表不能为空")
    private List<Long> ids;
}