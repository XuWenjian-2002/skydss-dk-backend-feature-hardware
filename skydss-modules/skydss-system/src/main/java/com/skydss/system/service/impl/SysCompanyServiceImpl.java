package com.skydss.system.service.impl;

import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNodeConfig;
import cn.hutool.core.lang.tree.TreeUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.system.domain.SysCompany;
import com.skydss.system.domain.SysDeptNew;
import com.skydss.system.domain.SysTenant;
import com.skydss.system.domain.vo.CompanyTreeNode;
import com.skydss.system.domain.vo.DeptTreeNode;
import com.skydss.system.mapper.SysCompanyMapper;
import com.skydss.system.mapper.SysDeptNewMapper;
import com.skydss.system.query.SysCompanyQuery;
import com.skydss.system.service.ISysCompanyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 公司表
 *
 * @author YLP yanliping@skydss.com
 * @since 2025-02-25
 */
@Service
public class SysCompanyServiceImpl extends ServiceImpl<SysCompanyMapper, SysCompany> implements ISysCompanyService {

    @Autowired
    private SysCompanyMapper sysCompanyMapper;

    @Autowired
    private SysDeptNewMapper sysDeptNewMapper;

    @Override
    public IPage<SysCompany> getSysCompanysPage(SysCompanyQuery query) {
        IPage<SysCompany> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<SysCompany> queryWrapper = new LambdaQueryWrapper<>();
        IPage<SysCompany> page1 = this.page(page, queryWrapper);
        return page1;
    }

    @Override
    public SysCompany getInfoById(String id) {
//        SysCompany sysCompany = sysCompanyMapper.selectById(id);

        MPJLambdaWrapper<SysCompany> mpjlambdaWrapperJoin = new MPJLambdaWrapper<SysCompany>()
                .selectAll(SysCompany.class)
                .selectAssociation(SysTenant.class, SysCompany::getSysTenant)
                .leftJoin(SysTenant.class, SysTenant::getTenantId, SysCompany::getTenantId)
                .eq(SysCompany::getCompanyId, id);

        SysCompany sysCompany = sysCompanyMapper.selectJoinOne(SysCompany.class, mpjlambdaWrapperJoin);

        return sysCompany;
    }

    @Override
    public int saveSysCompany(SysCompany sysCompany) {

        // 检查公司编码是否唯一
        if (isCompanyCodeExists(sysCompany.getCompanyCode())) {
            throw new IllegalArgumentException("公司编码已存在");
        }

        if(StringUtils.isBlank(sysCompany.getCompanyParentId())){
            sysCompany.setCompanyParentId("0");
        }
        int rows = sysCompanyMapper.insert(sysCompany);
        return rows;
    }

    @Override
    public int updateSysCompany(SysCompany sysCompany) {
        UpdateWrapper<SysCompany> updateWrapper = new UpdateWrapper<>();

        if (sysCompany == null || StringUtils.isBlank(sysCompany.getCompanyId())) {
            log.warn("Update failed: SysCompany or its ID is null");
            return 0;
        }

        int rows = sysCompanyMapper.updateById(sysCompany);
        return rows;
    }

    @Override
    public List<Tree<String>> getList() {
        List<SysCompany> list = sysCompanyMapper.selectList(null);
        List<CompanyTreeNode> list1 = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            CompanyTreeNode companyTreeNode = new CompanyTreeNode();
            companyTreeNode.setId(list.get(i).getCompanyId());
            companyTreeNode.setCompanyName(list.get(i).getCompanyName());
            companyTreeNode.setCompanyParentId(list.get(i).getCompanyParentId());
            companyTreeNode.setChildren(null);
            list1.add(companyTreeNode);
        }

        //整棵树
        TreeNodeConfig treeNodeConfig = new TreeNodeConfig();
        treeNodeConfig.setIdKey("id");
        treeNodeConfig.setParentIdKey("companyParentId");
        treeNodeConfig.setNameKey("name");
        treeNodeConfig.setWeightKey("id");
        // 最大递归深度
        treeNodeConfig.setDeep(3);
        List<Tree<String>> treeList = TreeUtil.build(list1, "0", treeNodeConfig, (treeNode, tree) -> {

            tree.putExtra("id",treeNode.getId());
            tree.putExtra("companyId",treeNode.getId());
            tree.setName(treeNode.getCompanyName());
            tree.putExtra("companyParentId",treeNode.getCompanyParentId());
            tree.putExtra("type","0");
            System.out.println(addDepartmentsToCompanies(treeNode.getId()));
            tree.putExtra("children",addDepartmentsToCompanies(treeNode.getId()));
//            tree.addChildren();
//            addDepartmentsToCompanies(treeNode.getId()).toString()

        });


        return treeList;
    }


    private List<Tree<String>> addDepartmentsToCompanies(String companyId) {
        QueryWrapper<SysDeptNew> queryWrapper = new QueryWrapper<>();
        List<SysDeptNew> deptId = sysDeptNewMapper.selectList(queryWrapper.eq("company_id", companyId));

        List<DeptTreeNode> deptTreeNodeList = new ArrayList<>();
        for (int i = 0; i < deptId.size(); i++) {
            DeptTreeNode deptTreeNode = new DeptTreeNode();
            deptTreeNode.setId(deptId.get(i).getDeptId());
            deptTreeNode.setDeptName(deptId.get(i).getDeptName());
            deptTreeNode.setDeptParentId(deptId.get(i).getDeptParentId());
            deptTreeNode.setChildren(null);
            deptTreeNodeList.add(deptTreeNode);

        }

        //整棵树
        TreeNodeConfig treeNodeConfig = new TreeNodeConfig();
        treeNodeConfig.setIdKey("id");
        treeNodeConfig.setParentIdKey("deptParentId");
        treeNodeConfig.setNameKey("deptName");
        treeNodeConfig.setWeightKey("id");
        // 最大递归深度
        treeNodeConfig.setDeep(3);
        List<Tree<String>> treeList = TreeUtil.build(deptTreeNodeList, "0", treeNodeConfig, (treeNode, tree) -> {

            tree.putExtra("name",treeNode.getDeptName());
            tree.putExtra("type","1");
            tree.putExtra("deptParentId",treeNode.getDeptParentId());
            tree.putExtra("companyId",companyId);
            tree.setId(treeNode.getId());
            tree.setParentId(treeNode.getDeptParentId());
            tree.putExtra("children",null);

        });

        return treeList;
    }

    private boolean isCompanyCodeExists(String code) {
        // 查询数据库中是否存在相同的msn
        MPJLambdaWrapper<SysCompany> lambdaWrapper = new MPJLambdaWrapper<SysCompany>()
                .eq(SysCompany::getCompanyCode, code)
                .eq(SysCompany::getDeleted, 0);
        long count = sysCompanyMapper.selectCount(lambdaWrapper);
        return count > 0;
    }

}