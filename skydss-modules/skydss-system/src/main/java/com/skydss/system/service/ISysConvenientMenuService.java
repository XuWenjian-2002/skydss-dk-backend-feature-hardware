package com.skydss.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.skydss.system.domain.SysConvenientMenu;
import com.skydss.system.query.SysConvenientMenuQuery;


/**
 * 便捷菜单权限表
 *
 * @author YLP yanliping@skydss.com
 * @since 2024-10-30
 */
public interface ISysConvenientMenuService extends IService<SysConvenientMenu> {

    IPage<SysConvenientMenu> getSysConvenientMenusPage(SysConvenientMenuQuery query);

    SysConvenientMenu getInfoById(String id);

    int saveSysConvenientMenu(SysConvenientMenu sysConvenientMenu);

    int updateSysConvenientMenu(SysConvenientMenu sysConvenientMenu);
}