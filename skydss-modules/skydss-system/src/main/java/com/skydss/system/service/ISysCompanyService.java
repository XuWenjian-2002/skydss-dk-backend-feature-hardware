package com.skydss.system.service;

import cn.hutool.core.lang.tree.Tree;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.system.domain.SysCompany;
import com.skydss.system.query.SysCompanyQuery;

import java.util.List;


/**
 * 公司表
 *
 * @author YLP yanliping@skydss.com
 * @since 2025-02-25
 */
public interface ISysCompanyService extends IService<SysCompany> {

    IPage<SysCompany> getSysCompanysPage(SysCompanyQuery query);

    SysCompany getInfoById(String id);

    int saveSysCompany(SysCompany sysCompany);

    int updateSysCompany(SysCompany sysCompany);

    List<Tree<String>> getList();
}