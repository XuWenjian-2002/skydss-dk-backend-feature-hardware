package com.skydss.media.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "搜索文件表单")
public class SearchFilesForm {

    @Schema(description = "搜索关键字（模糊匹配文件名）")
    @NotBlank(message = "关键字不能为空")
    private String keyword;

    @Schema(description = "文件类型列表（1=图片，2=视频，3=音频，4=文件夹；空则查所有类型）")
    private List<Integer> fileTypes;
}
