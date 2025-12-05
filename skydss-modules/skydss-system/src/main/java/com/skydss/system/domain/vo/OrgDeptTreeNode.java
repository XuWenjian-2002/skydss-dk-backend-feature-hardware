package com.skydss.system.domain.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class OrgDeptTreeNode {
    private String id;
    private String name;
    private String parentId;
    private String type;
    private List<OrgDeptTreeNode> children = new ArrayList<>();
}
