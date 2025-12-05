package com.skydss.system.domain.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CompanyTreeNode {
    private String id;
    private String companyName;
    private String companyParentId;
    private List<CompanyTreeNode> children = new ArrayList<>();
}
