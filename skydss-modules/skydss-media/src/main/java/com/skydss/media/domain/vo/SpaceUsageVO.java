package com.skydss.media.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "媒体空间使用情况VO")
public class SpaceUsageVO {
    @Schema(description = "照片统计信息")
    private FileTypeStatsVO photo;

    @Schema(description = "视频统计信息")
    private FileTypeStatsVO video;

    @Schema(description = "压缩包统计信息")
    private FileTypeStatsVO compressed;

    @Schema(description = "已用总空间（兆）")
    private Long usedSpace;

    @Schema(description = "剩余空间（兆）")
    private Long remainingSpace;
}