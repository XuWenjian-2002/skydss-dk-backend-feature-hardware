package com.skydss.system.api;

import com.skydss.common.core.constant.ServiceNameConstants;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.system.api.domain.Aircraft;
import com.skydss.system.api.domain.AircraftQuery;

import com.skydss.system.api.factory.RemoteDataCenterFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 数据中心服务
 * 
 * @author YLP
 */
@FeignClient(contextId = "remoteDataCenterService", value = ServiceNameConstants.DATACENTER_SERVICE, fallbackFactory = RemoteDataCenterFallbackFactory.class)
public interface RemoteDataCenterService
{
    /**
     * 获取航空器列表信息
     */
    @PostMapping("/aircraft/list/activiti")
    public AjaxResult getInfoPage(@RequestBody AircraftQuery query);


    /**
     * 根据一串ID筛选航空器
     */

    @GetMapping("/aircraft/getByIds/{ids}")
    public AjaxResult getByIds(@PathVariable("ids") String[] ids);


    @GetMapping("/aircraft/getListByIds/{ids}")
    public List<Aircraft> getListByIds(@PathVariable("ids") String[] ids);


    /**
     * 根据一串ID筛选航空器,返回AjaxResult,分页
     */
    @PostMapping("/aircraft/getByIdsPage/{ids}")
    public AjaxResult getByIdsPage(@PathVariable("ids") String[] ids,@RequestBody AircraftQuery query);
}
