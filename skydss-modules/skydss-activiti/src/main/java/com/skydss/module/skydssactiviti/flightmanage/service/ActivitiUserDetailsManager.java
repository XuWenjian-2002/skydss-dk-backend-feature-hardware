package com.skydss.module.skydssactiviti.flightmanage.service;

import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.system.api.domain.SysUser;
import com.skydss.system.api.model.LoginUser;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import  org.springframework.security.core.userdetails.User;

import java.util.Collections;

public class ActivitiUserDetailsManager implements UserDetailsService {


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = loginUser.getSysUser();
        System.out.println(sysUser.getRoles().get(0).getRoleKey());
//        String postCode = sysUser.getUserName();
//        postCode="GROUP_"+postCode;
        return  new User(sysUser.getUserName(), "", Collections.singletonList(new SimpleGrantedAuthority("ROLE_ACTIVITI_USER")));

//        if (sysUser.getRoles().get(0).getRoleKey().equals("common")){
//            return  new User(sysUser.getUserName(), "", Collections.singletonList(new SimpleGrantedAuthority("ROLE_ACTIVITI_USER")));
//        }else{
//            return  new User(sysUser.getUserName(), "", Collections.singletonList(new SimpleGrantedAuthority("ROLE_ACTIVITI_ADMIN")));
//        }

    }


}
