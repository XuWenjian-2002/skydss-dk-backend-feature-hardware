package com.skydss.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.common.core.utils.StringUtils;
import com.skydss.manage.entity.AirspaceRoute;
import com.skydss.manage.mapper.AirspaceRouteMapper;
import com.skydss.manage.query.AirspaceRouteQuery;
import com.skydss.manage.service.IAirspaceRouteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 航道
 *
 * @author yjh 
 * @since 2024-11-26
 */
@Service
public class AirspaceRouteServiceImpl extends ServiceImpl<AirspaceRouteMapper, AirspaceRoute> implements IAirspaceRouteService {

    @Autowired
    private AirspaceRouteMapper airspaceRouteMapper;

    @Override
    public IPage<AirspaceRoute> getAirspaceRoutesPage(AirspaceRouteQuery query) {
        IPage<AirspaceRoute> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<AirspaceRoute> queryWrapper = new LambdaQueryWrapper<>();

        if (StringUtils.isNotBlank(query.getName())) {
            queryWrapper.like(AirspaceRoute::getName, query.getName());
        }

        if (StringUtils.isNotEmpty(query.getStatus())) {
            queryWrapper.eq(AirspaceRoute::getStatus, query.getStatus());
        }

        // 根据 sortOrder 决定排序方式
        if ("ASC".equalsIgnoreCase(query.getTimeSortOrder())) {
            queryWrapper.orderByAsc(AirspaceRoute::getUpdateTime);
        } else if ("DESC".equalsIgnoreCase(query.getTimeSortOrder())) {
            queryWrapper.orderByDesc(AirspaceRoute::getUpdateTime);
        }

        page = this.page(page, queryWrapper);
        return page;
    }

    @Override
    public AirspaceRoute getInfoById(String id) {
        AirspaceRoute airspaceRoute = airspaceRouteMapper.selectById(id);
        return airspaceRoute;
    }

    @Override
    public int saveAirspaceRoute(AirspaceRoute airspaceRoute) {
        airspaceRoute.setIsLocked(0);
        int rows = airspaceRouteMapper.insert(airspaceRoute);
        return rows;
    }

    @Override
    public String getSaveAirspaceRoute(AirspaceRoute airspaceRoute) {
        airspaceRoute.setIsLocked(0);
        airspaceRouteMapper.insert(airspaceRoute);
        String id = airspaceRoute.getId();
        return id;
    }

    @Override
    public int updateAirspaceRoute(AirspaceRoute airspaceRoute) {
        UpdateWrapper<AirspaceRoute> updateWrapper = new UpdateWrapper<>();
        int rows = airspaceRouteMapper.updateById(airspaceRoute);
        return rows;
    }

}