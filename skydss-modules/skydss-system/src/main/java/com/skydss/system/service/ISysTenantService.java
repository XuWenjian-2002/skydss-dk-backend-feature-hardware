package com.skydss.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.system.domain.SysTenant;
import com.skydss.system.query.SysTenantQuery;

import java.util.List;


/**
 * 租户表
 *
 * @author YLP yanliping@skydss.com
 * @since 2025-02-25
 */
public interface ISysTenantService extends IService<SysTenant> {

    IPage<SysTenant> getSysTenantsPage(SysTenantQuery query);

    SysTenant getInfoById(String id);

    int saveSysTenant(SysTenant sysTenant);

    int updateSysTenant(SysTenant sysTenant);

    String importSysTenant(List<SysTenant> sysTenantList, boolean updateSupport, String operName);
}