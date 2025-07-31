package com.skydss.system.service.impl;

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.skydss.common.core.exception.ServiceException;
import com.skydss.system.domain.SysTenant;
import com.skydss.system.mapper.SysTenantMapper;
import com.skydss.system.query.SysTenantQuery;
import com.skydss.system.service.ISysTenantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 租户表
 *
 * @author YLP yanliping@skydss.com
 * @since 2025-02-25
 */
@Service
public class SysTenantServiceImpl extends ServiceImpl<SysTenantMapper, SysTenant> implements ISysTenantService {

    @Autowired
    private SysTenantMapper sysTenantMapper;

    @Override
    public IPage<SysTenant> getSysTenantsPage(SysTenantQuery query) {

        Page<SysTenant> page1 = new Page<>(query.getPage(), query.getSize());
        page1=sysTenantMapper.getSysTenantBySearchValue(page1,query.getSearchValue());
        return page1;
    }

    @Override
    public SysTenant getInfoById(String id) {
        SysTenant sysTenant = sysTenantMapper.selectById(id);
        return sysTenant;
    }

    @Override
    public int saveSysTenant(SysTenant sysTenant) {
//        sysTenant.setTenantState("启用");
        int rows = sysTenantMapper.insert(sysTenant);
        return rows;
    }

    @Override
    public int updateSysTenant(SysTenant sysTenant) {
        UpdateWrapper<SysTenant> updateWrapper = new UpdateWrapper<>();
        int rows = sysTenantMapper.updateById(sysTenant);
        return rows;
    }

    @Override
    public String importSysTenant(List<SysTenant> sysTenantList, boolean updateSupport, String operName) {
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        try {
            int successNum = 0;
            if (CollectionUtils.isNotEmpty(sysTenantList)) {
                for (SysTenant sysTenant : sysTenantList) {
                    successNum= sysTenantMapper.insert(sysTenant);
                    successNum++;
                }
            }
            successMsg.append("操作成功");
        }catch (Exception e){
            failureMsg.append("操作失败");
            throw new ServiceException(failureMsg.toString());
        }

        return successMsg.toString();

    }
}