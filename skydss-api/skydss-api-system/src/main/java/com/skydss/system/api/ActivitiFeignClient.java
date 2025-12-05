package com.skydss.system.api;

import com.skydss.common.core.constant.ServiceNameConstants;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.system.api.factory.ActivitiFeignClientFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 流程引擎服务远程服务客户端
 * 
 * @author yjh
 */
@FeignClient(contextId = "remoteActivitiClient", name = ServiceNameConstants.ACTIVITI_SERVICE, fallbackFactory = ActivitiFeignClientFallbackFactory.class)
public interface ActivitiFeignClient {
    /**
     * 启动飞行服务审批流程
     * @param flightServiceInfo 包含审批信息的Map
     * @return 统一响应对象
     */
    @PostMapping("/flightservice/start")
    AjaxResult startFlightServiceApproval(@RequestBody Map<String, Object> flightServiceInfo);

}
