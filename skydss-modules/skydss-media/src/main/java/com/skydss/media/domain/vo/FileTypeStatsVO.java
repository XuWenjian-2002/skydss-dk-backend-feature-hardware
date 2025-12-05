package com.skydss.media.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "文件类型统计信息VO")
public class FileTypeStatsVO {
    @Schema(description = "文件数量")
    private Long count = 0L;

    @Schema(description = "总大小（兆）")
    private Long size = 0L;
}