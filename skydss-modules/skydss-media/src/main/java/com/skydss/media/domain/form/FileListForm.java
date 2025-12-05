package com.skydss.media.domain.form;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 获取文件列表查询表单
 *
 * @author yuejh
 * @since 2025-09-01
 */
@Data
@Schema(description = "获取文件列表查询表单")
public class FileListForm {

    @Schema(description = "父级ID")
    @NotNull(message = "父级ID不能为空")
    private Long parentId;

    @Schema(description = "文件类型列表（1=图片，2=视频，3=压缩包，4=文件夹；空则查所有类型）")
    private List<Integer> fileTypes;

    @Schema(description = "文件/文件夹名称（模糊匹配）")
    private String filename;

    @Schema(description = "是否获取子文件")
    @NotNull(message = "是否获取子文件不能为空")
    private Boolean getSubFiles;

    @Schema(description = "日期范围数组，格式：[开始日期, 结束日期]，元素格式为yyyy-MM-dd（均包含当天），空则不限制日期")
    @JsonFormat(pattern = "yyyy-MM-dd") // 指定日期解析格式
    @Size(min = 0, max = 2, message = "日期范围数组长度只能是0或2") // 限制数组长度
    private List<LocalDate> date; // 接收前端的date数组
}