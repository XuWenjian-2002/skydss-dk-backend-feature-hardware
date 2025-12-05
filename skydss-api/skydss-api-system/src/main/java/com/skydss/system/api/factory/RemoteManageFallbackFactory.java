package com.skydss.system.api.factory;

import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.system.api.RemoteManageService;
import com.skydss.system.api.domain.Aircraft;
import com.skydss.system.api.domain.Airport;
import com.skydss.system.api.domain.AirspaceLine;
import com.skydss.system.api.domain.AirspaceRoute;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 数据中心
 * 
 * @author ylp
 */
@Component
public class RemoteManageFallbackFactory implements FallbackFactory<RemoteManageService>
{
    private static final Logger log = LoggerFactory.getLogger(RemoteManageFallbackFactory.class);

    @Override
    public RemoteManageService create(Throwable throwable)
    {
        log.error("管理中心服务调用失败:{}", throwable.getMessage());
        return new RemoteManageService()
        {
            @Override
            public AjaxResult getInfo(String[] ids) {
                return AjaxResult.warn("获取数据失败");
            }

            @Override
            public String getAdd(AirspaceRoute airspaceRoute) {
                return "添加数据失败";
            }

            @Override
            public String getAdd(AirspaceLine airspaceLine) {
                return "添加数据失败";
            }


            @Override
            public AjaxResult edit(AirspaceLine airspaceLine) {
                return AjaxResult.warn("获取数据失败");
            }

            @Override
            public AjaxResult edit(AirspaceRoute airspaceRoute) {
                return AjaxResult.warn("获取数据失败");
            }

            @Override
            public AjaxResult addAircraft(Aircraft aircraft) {
                return AjaxResult.warn("获取数据失败");
            }

            @Override
            public AjaxResult getAircraftBySn(String sn) {
                return AjaxResult.warn("获取数据失败");
            }

            @Override
            public AjaxResult editAircraft(Aircraft aircraft) {
                return AjaxResult.warn("获取数据失败");
            }

            @Override
            public AjaxResult addAirport(Airport airport) {
                return AjaxResult.warn("获取数据失败");
            }

            @Override
            public AjaxResult getAirportBySn(String sn) {
                return AjaxResult.warn("获取数据失败");
            }

            @Override
            public AjaxResult editAirport(Airport airport) {return AjaxResult.warn("获取数据失败");
            }

            @Override
            public AjaxResult getIdByDeviceModelKey(String deviceModelKey) {return AjaxResult.warn("获取数据失败");
            }
        };
    }
}
