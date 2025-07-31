package com.skydss.module.skydssdatacenter.aircraft.service.impl;

import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNodeConfig;
import cn.hutool.core.lang.tree.TreeUtil;
import com.skydss.module.skydssdatacenter.aircraft.dto.CategoryTreeNode;
import com.skydss.module.skydssdatacenter.aircraft.entity.UrlEntity;
import com.skydss.module.skydssdatacenter.aircraft.mapper.UrlMapper;
import com.skydss.module.skydssdatacenter.aircraft.service.UrlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UrlServiceImpl implements UrlService {

    @Autowired
    private UrlMapper urlDao;

    @Override
    public List<Tree<Integer>>  getList() {
        List<UrlEntity> list = urlDao.selectList(null);
        List<CategoryTreeNode> list1 = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            CategoryTreeNode categoryTreeNode = new CategoryTreeNode();
            categoryTreeNode.setId(list.get(i).getId());
            categoryTreeNode.setName(list.get(i).getName());
            categoryTreeNode.setParentId(list.get(i).getParentId());
            categoryTreeNode.setSelectPath(list.get(i).getSelectPath());
            categoryTreeNode.setSelectByIdPath(list.get(i).getSelectByIdPath());
            categoryTreeNode.setSelectNamePath(list.get(i).getSelectNamePath());
            categoryTreeNode.setDeletePath(list.get(i).getDeletePath());
            categoryTreeNode.setInsertPath(list.get(i).getInsertPath());
            categoryTreeNode.setUpdatePath(list.get(i).getUpdatePath());
            categoryTreeNode.setExportPath(list.get(i).getExportPath());
            categoryTreeNode.setExportByIdPath(list.get(i).getExportByIdPath());
            categoryTreeNode.setImportPath(list.get(i).getImportPath());
            categoryTreeNode.setImportTemplatePath(list.get(i).getImportTemplatePath());
            categoryTreeNode.setNotNull(list.get(i).getNotNull());
            categoryTreeNode.setProp(list.get(i).getProp());
            categoryTreeNode.setTypeId(list.get(i).getTypeId());
            categoryTreeNode.setClassId(list.get(i).getClassId());
            categoryTreeNode.setChildren(null);
            list1.add(categoryTreeNode);
        }

        //整棵树
        TreeNodeConfig treeNodeConfig = new TreeNodeConfig();
        treeNodeConfig.setIdKey("id");
        treeNodeConfig.setParentIdKey("parentId");
        treeNodeConfig.setNameKey("deptName");
        treeNodeConfig.setWeightKey("id");
        // 最大递归深度
        treeNodeConfig.setDeep(3);
        List<Tree<Integer>> treeList = TreeUtil.build(list1, 0, treeNodeConfig, (treeNode, tree) -> {
            tree.setId(treeNode.getId());
            tree.setName(treeNode.getName());
            tree.setParentId(Integer.valueOf(treeNode.getParentId()));
            tree.putExtra("prop", treeNode.getProp());
            tree.putExtra("selectPath", treeNode.getSelectPath());
            tree.putExtra("selectByIdPath", treeNode.getSelectByIdPath());
            tree.putExtra("selectNamePath", treeNode.getSelectNamePath());
            tree.putExtra("deletePath", treeNode.getDeletePath());
            tree.putExtra("insertPath", treeNode.getInsertPath());
            tree.putExtra("updatePath", treeNode.getUpdatePath());
            tree.putExtra("exportPath", treeNode.getExportPath());
            tree.putExtra("exportByIdPath", treeNode.getExportByIdPath());
            tree.putExtra("importPath", treeNode.getImportPath());
            tree.putExtra("importTemplatePath", treeNode.getImportTemplatePath());
            tree.putExtra("notNull", treeNode.getNotNull());
            tree.putExtra("typeId", treeNode.getTypeId());
            tree.putExtra("classId", treeNode.getClassId());

        });


        return treeList;
    }
}
