package com.skydss.system.api.factory;

import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.system.api.ActivitiFeignClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ActivitiFeignClientFallbackFactory implements FallbackFactory<ActivitiFeignClient> {

    private static final Logger log = LoggerFactory.getLogger(ActivitiFeignClientFallbackFactory.class);

    @Override
    public ActivitiFeignClient create(Throwable cause) {
        return new ActivitiFeignClient() {

            @Override
            public AjaxResult startFlightServiceApproval(Map<String, Object> flightServiceInfo) {
                log.error("启动飞行服务审批流程失败: {}", cause.getMessage());
                return AjaxResult.error("飞行服务审批启动失败: " + cause.getMessage());
            }
        };
    }
}