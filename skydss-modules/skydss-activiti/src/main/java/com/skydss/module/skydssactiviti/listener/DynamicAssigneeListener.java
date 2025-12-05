package com.skydss.module.skydssactiviti.listener;


import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.springframework.stereotype.Component;

@Component
public class DynamicAssigneeListener implements TaskListener {

    @Override
    public void notify(DelegateTask delegateTask) {

        try {
            String taskDefinitionKey = delegateTask.getTaskDefinitionKey();
            String currentUserRole = (String) delegateTask.getVariable("currentUserRole");

            if ("创建审批".equals(taskDefinitionKey)) {
                delegateTask.setAssignee((String) delegateTask.getVariable("supervisor"));
            } else if ("管理员审批".equals(taskDefinitionKey)) {
                if ("admin".equals(currentUserRole)) {
                delegateTask.setAssignee((String) delegateTask.getVariable("supervisor"));
                } else {
                    // 如果不是 admin，抛出异常或进行其他处理
                    throw new RuntimeException("Only admin users can perform this task.");
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }

    }
}
