package com.skydss.system.api;

import com.skydss.common.core.constant.ServiceNameConstants;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.system.api.form.FlightServiceApproveStatusForm;
import com.skydss.system.api.factory.FlightServiceFeignClientFallbackFactory;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * 飞行服务服务远程服务客户端
 * 
 * @author yjh
 */
@FeignClient(contextId = "remoteFlightServiceClient", name = ServiceNameConstants.FLIGHTSERVICE_SERVICE, fallbackFactory = FlightServiceFeignClientFallbackFactory.class)
public interface FlightServiceFeignClient {

    /**
     *
     * @param
     * @return 统一响应对象
     */
    @PostMapping("/updateApproveStatus")
    AjaxResult updateFlightServiceApproveStatus(@RequestBody @Valid FlightServiceApproveStatusForm form);

}
