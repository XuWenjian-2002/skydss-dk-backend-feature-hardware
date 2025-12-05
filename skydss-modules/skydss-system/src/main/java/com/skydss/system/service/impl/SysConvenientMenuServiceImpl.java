package com.skydss.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.system.api.domain.SysUser;
import com.skydss.system.api.model.LoginUser;
import com.skydss.system.domain.SysConvenientMenu;
import com.skydss.system.mapper.SysConvenientMenuMapper;
import com.skydss.system.query.SysConvenientMenuQuery;
import com.skydss.system.service.ISysConvenientMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 便捷菜单权限表
 *
 * @author YLP yanliping@skydss.com
 * @since 2024-10-30
 */
@Service
public class SysConvenientMenuServiceImpl extends ServiceImpl<SysConvenientMenuMapper, SysConvenientMenu> implements ISysConvenientMenuService {

    @Autowired
    private SysConvenientMenuMapper sysConvenientMenuMapper;

    @Override
    public IPage<SysConvenientMenu> getSysConvenientMenusPage(SysConvenientMenuQuery query) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        IPage<SysConvenientMenu> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<SysConvenientMenu> queryWrapper = new LambdaQueryWrapper<SysConvenientMenu>()
                .eq(SysConvenientMenu::getCreateBy, sysUser.getUserId());
        IPage<SysConvenientMenu> page1 = this.page(page, queryWrapper);
        return page1;
    }

    @Override
    public SysConvenientMenu getInfoById(String id) {
        SysConvenientMenu sysConvenientMenu = sysConvenientMenuMapper.selectById(id);
        return sysConvenientMenu;
    }

    @Override
    public int saveSysConvenientMenu(SysConvenientMenu sysConvenientMenu) {
        int rows = sysConvenientMenuMapper.insert(sysConvenientMenu);
        return rows;
    }

    @Override
    public int updateSysConvenientMenu(SysConvenientMenu sysConvenientMenu) {
        UpdateWrapper<SysConvenientMenu> updateWrapper = new UpdateWrapper<>();
        int rows = sysConvenientMenuMapper.updateById(sysConvenientMenu);
        return rows;
    }

}