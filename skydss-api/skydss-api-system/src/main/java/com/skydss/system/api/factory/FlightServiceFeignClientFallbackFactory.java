package com.skydss.system.api.factory;

import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.system.api.FlightServiceFeignClient;
import com.skydss.system.api.form.FlightServiceApproveStatusForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class FlightServiceFeignClientFallbackFactory implements FallbackFactory<FlightServiceFeignClient> {

    private static final Logger log = LoggerFactory.getLogger(FlightServiceFeignClientFallbackFactory.class);

    @Override
    public FlightServiceFeignClient create(Throwable cause) {

        return new FlightServiceFeignClient() {
            @Override
            public AjaxResult updateFlightServiceApproveStatus(FlightServiceApproveStatusForm form) {
                log.error("修改飞行服务审批状态失败: {}", cause.getMessage());
                return AjaxResult.error("修改飞行服务审批状态失败: " + cause.getMessage());
            }
        };
    }

}