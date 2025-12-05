package com.skydss.media.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 文件夹树节点VO
 * @author yuejh
 * @since 2025-08-30
 */
@Data
@Schema(description = "文件夹树节点展示对象")
public class FolderTreeNodeVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "文件/文件夹名称")
    private String filename;

    @Schema(description = "父级ID")
    private Long parentId;

    @Schema(description = "节点显示标题")
    private String label;

    @Schema(description = "子节点列表")
    private List<FolderTreeNodeVO> children = new ArrayList<>();

    public FolderTreeNodeVO() {
    }

    public FolderTreeNodeVO(Long id, String filename, Long parentId) {
        this.id = id;
        this.filename = filename;
        this.parentId = parentId;
        this.label = filename; // label与文件名保持一致
    }
}