package com.skydss.media.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

/**
 * 批量移动文件/文件夹表单
 * @author yuejh
 * @since 2025-08-30
 */
@Data
@Schema(description = "批量移动文件/文件夹表单")
public class MoveFilesForm {

    @Schema(description = "需要移动的文件/文件夹ID列表")
    @NotEmpty(message = "ID列表不能为空")
    private List<Long> ids;

    @Schema(description = "目标文件夹ID")
    @NotNull(message = "目标文件夹ID不能为空")
    private Long targetParentId;
}