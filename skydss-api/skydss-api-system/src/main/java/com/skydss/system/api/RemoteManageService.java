package com.skydss.system.api;

import com.skydss.common.core.constant.ServiceNameConstants;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.system.api.domain.Aircraft;
import com.skydss.system.api.domain.Airport;
import com.skydss.system.api.domain.AirspaceLine;
import com.skydss.system.api.domain.AirspaceRoute;
import com.skydss.system.api.factory.RemoteManageFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


/**
 * 管理中心服务
 * 
 * @author YLP
 */
@FeignClient(contextId = "remoteManageService", value = ServiceNameConstants.MANAGE_SERVICE, fallbackFactory = RemoteManageFallbackFactory.class)
public interface RemoteManageService
{
    /**
     * 获取空域信息列表
     */
    @GetMapping("/airspace/getAirspace/{ids}")
    public AjaxResult getInfo(@PathVariable("ids") String[] ids);

    /**
     * 新增airspace_route
     */
    @PostMapping("/airspaceRoute/add")
    public String getAdd(@Validated @RequestBody AirspaceRoute airspaceRoute);



    @PostMapping("/airspaceLine/add")
    public String getAdd(@Validated @RequestBody AirspaceLine airspaceLine);


    /**
     * 修改airspace_route
     */
    @PutMapping("/airspaceRoute")
    public AjaxResult edit(@RequestBody AirspaceRoute airspaceRoute);


    /**
     * 修改航线
     */
    @PutMapping("/airspaceLine")
    public AjaxResult edit(@RequestBody AirspaceLine airspaceLine);

    /**
     * 新增航空器
     */
    @PostMapping("/aircraft/add")
    public AjaxResult addAircraft(@Validated @RequestBody Aircraft aircraft);

    /**
     * 获取航空器信息
     */
    @GetMapping("/aircraft/sn/{sn}")
    public AjaxResult getAircraftBySn(@PathVariable("sn") String sn);

    /**
     * 修改航空器
     */
    @PutMapping("/aircraft/edit")
    public AjaxResult editAircraft(@RequestBody Aircraft aircraft);

    /**
     * 获取航空器信息
     */
    @GetMapping("/aircraft/deviceModelKey/{deviceModelKey}")
    public AjaxResult getIdByDeviceModelKey(@PathVariable("deviceModelKey") String deviceModelKey);

    /**
     * 新增起降场
     */
    @PostMapping("/airport")
    public AjaxResult addAirport(@Validated @RequestBody Airport airport);

    /**
     * 获取起降场信息
     */
    @GetMapping("/airport/sn/{sn}")
    public AjaxResult getAirportBySn(@PathVariable("sn") String sn);

    /**
     * 修改起降场
     */
    @PutMapping("/airport")
    public AjaxResult editAirport(@RequestBody Airport airport);

}
