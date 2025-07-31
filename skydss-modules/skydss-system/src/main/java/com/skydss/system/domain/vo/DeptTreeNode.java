package com.skydss.system.domain.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class DeptTreeNode {
    private String id;
    private String deptName;
    private String deptParentId;
    private List<DeptTreeNode> children = new ArrayList<>();
}
