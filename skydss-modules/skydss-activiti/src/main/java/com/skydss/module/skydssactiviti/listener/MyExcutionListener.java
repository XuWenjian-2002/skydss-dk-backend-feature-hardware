package com.skydss.module.skydssactiviti.listener;

import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.system.api.domain.SysUser;
import com.skydss.system.api.model.LoginUser;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;

//public class MyExcutionListener implements TaskListener {
//    @Override
//    public void notify(DelegateTask delegateTask) {
//        LoginUser loginUser = SecurityUtils.getLoginUser();
//        SysUser sysUser = loginUser.getSysUser();
//        if(delegateTask.getName().equals("管理员审批")&&
//                delegateTask.getEventName().equals("take")){
//            delegateTask.setVariable("assignee",sysUser.getUserName());}
//    }
//}
