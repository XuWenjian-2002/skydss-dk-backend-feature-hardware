package com.skydss.module.skydssdatacenter.aircraft.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CategoryTreeNode {
    private Integer id;
    private String name;
    private String selectPath;
    private String selectByIdPath;
    private String selectNamePath;
    private String deletePath;
    private String insertPath;
    private String updatePath;
    private String exportPath;
    private String exportByIdPath;
    private String importPath;
    private String importTemplatePath;
    private String notNull;
    private Integer parentId;
    private String prop;
    private Integer typeId;
    private Integer classId;
    private List<CategoryTreeNode> children = new ArrayList<>();
}
