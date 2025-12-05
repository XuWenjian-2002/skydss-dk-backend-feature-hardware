package com.skydss.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.skydss.common.core.web.controller.BaseController;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.common.log.annotation.Log;
import com.skydss.common.log.enums.BusinessType;

import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.system.api.domain.SysUser;
import com.skydss.system.api.model.LoginUser;
import com.skydss.system.domain.SysConvenientMenu;
import com.skydss.system.domain.vo.SysMenuDTO;
import com.skydss.system.mapper.SysConvenientMenuMapper;
import com.skydss.system.query.SysConvenientMenuQuery;
import com.skydss.system.service.ISysConvenientMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.skydss.common.security.utils.SecurityUtils.getLoginUser;

/**
* 便捷菜单权限表 前端控制器
*
* @author YLP
* @date 2024-10-30
*/
@RestController
@RequestMapping("/sysConvenientMenu")
public class SysConvenientMenuController extends BaseController{

    @Autowired
    private ISysConvenientMenuService sysConvenientMenuService;

    @Autowired
    private SysConvenientMenuMapper sysConvenientMenuMapper;




    /**
    * 查询sys_convenient_menu列表
    */
    @PostMapping("/list")
    public AjaxResult list(@RequestBody SysConvenientMenuQuery sysConvenientMenuQuery){
        IPage<SysConvenientMenu> sysConvenientMenusPage = sysConvenientMenuService.getSysConvenientMenusPage(sysConvenientMenuQuery);
        List<SysConvenientMenu> records = sysConvenientMenusPage.getRecords();
        List<SysMenuDTO> routeMenusDTO = new ArrayList<>();

        for (SysConvenientMenu sysConvenientMenu : records){

            SysConvenientMenu byId = null;
            byId = sysConvenientMenuService.getById(sysConvenientMenu.getParentId());
            SysMenuDTO sysMenuDTO = new SysMenuDTO();
                if (byId!=null){
                        sysMenuDTO.setPath(byId.getPath()+"/"+sysConvenientMenu.getPath());
                }else {
                        sysMenuDTO.setPath(sysConvenientMenu.getPath());
                }


            sysMenuDTO.setMenuName(sysConvenientMenu.getMenuName());
            sysMenuDTO.setIcon(sysConvenientMenu.getIcon());
            sysMenuDTO.setComponent(sysConvenientMenu.getComponent());
            routeMenusDTO.add(sysMenuDTO);
        }
        return success(routeMenusDTO);
    }

    /**
    * 获取sys_convenient_menu详细信息
    */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id){
        return success(sysConvenientMenuService.getInfoById(id));
    }


    /**
    * 新增sys_convenient_menu
    */
    @Log(title = "sys_convenient_menu管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody List<SysConvenientMenu> sysConvenientMenu){
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        sysConvenientMenuMapper.deleteByCreateBy(sysUser.getUserId());
        for (SysConvenientMenu menu:sysConvenientMenu){
            sysConvenientMenuService.saveSysConvenientMenu(menu);
        }
        return toAjax(1);
    }

    /**
    * 修改sys_convenient_menu
    */
    @Log(title = "sys_convenient_menu管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysConvenientMenu sysConvenientMenu){
        return toAjax(sysConvenientMenuService.updateSysConvenientMenu(sysConvenientMenu));
    }

    /**
    * 删除sys_convenient_menu
    */
    @Log(title = "sys_convenient_menu管理", businessType = BusinessType.DELETE)
    @DeleteMapping("{ids}")
    public AjaxResult remove(@PathVariable("ids") String[] ids){
        return toAjax(sysConvenientMenuService.removeBatchByIds(Arrays.asList(ids)));
    }
}
