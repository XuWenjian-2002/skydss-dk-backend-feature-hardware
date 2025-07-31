package com.skydss.module.skydssactiviti.listener;

import com.skydss.common.security.utils.SecurityUtils;
import com.skydss.system.api.domain.SysUser;
import com.skydss.system.api.model.LoginUser;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;

//public class MyTaskListener implements TaskListener {
//
//    @Override
//    public void notify(DelegateTask delegateTask) {
//        LoginUser loginUser = SecurityUtils.getLoginUser();
//        SysUser sysUser = loginUser.getSysUser();
//        if(delegateTask.getName().equals("创建审批")){
//        delegateTask.setVariable("assignee",sysUser.getUserName());
//}
//    }
//}
