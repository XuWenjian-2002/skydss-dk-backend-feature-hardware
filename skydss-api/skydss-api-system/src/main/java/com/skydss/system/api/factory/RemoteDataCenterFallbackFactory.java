package com.skydss.system.api.factory;

import com.skydss.common.core.domain.R;
import com.skydss.common.core.web.domain.AjaxResult;
import com.skydss.system.api.RemoteDataCenterService;
import com.skydss.system.api.RemoteUserService;
import com.skydss.system.api.domain.Aircraft;
import com.skydss.system.api.domain.AircraftQuery;
import com.skydss.system.api.domain.SysUser;
import com.skydss.system.api.model.LoginUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 数据中心
 * 
 * @author ylp
 */
@Component
public class RemoteDataCenterFallbackFactory implements FallbackFactory<RemoteDataCenterService>
{
    private static final Logger log = LoggerFactory.getLogger(RemoteDataCenterFallbackFactory.class);

    @Override
    public RemoteDataCenterService create(Throwable throwable)
    {
        log.error("数据中心服务调用失败:{}", throwable.getMessage());
        return new RemoteDataCenterService()
        {
            @Override
            public AjaxResult getInfoPage(AircraftQuery query) {
                return AjaxResult.warn("获取数据失败");
            }

            @Override
            public AjaxResult getByIds(String[] ids) {
                return AjaxResult.warn("获取数据失败");
            }

            @Override
            public List<Aircraft> getListByIds(String[] ids) {
                return List.of();
            }

            @Override
            public AjaxResult getByIdsPage(String[] ids, AircraftQuery query) {
                return AjaxResult.warn("获取分页数据失败");
            }
        };
    }
}
