package com.skydss.module.skydssdatacenter.airspace.service.impl;

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.skydss.common.core.exception.ServiceException;
import com.skydss.module.skydssdatacenter.aircraft.entity.Aircraft;
import com.skydss.module.skydssdatacenter.airspace.entity.AirspaceRouteEntity;
import com.skydss.module.skydssdatacenter.airspace.mapper.AirspaceRouteMapper;
import com.skydss.module.skydssdatacenter.airspace.query.AirspaceRouteQuery;
import com.skydss.module.skydssdatacenter.airspace.service.AirspaceRouteService;
import com.skydss.module.skydssdatacenter.device.entity.AirportEntity;
import lombok.AllArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 空域信息_航线
 *
 * @author YLP yanliping@skydsss.com
 * @since 1.0.0 2024-08-30
 */
@Service
@AllArgsConstructor
public class AirspaceRouteServiceImpl extends ServiceImpl<AirspaceRouteMapper, AirspaceRouteEntity> implements AirspaceRouteService {

    @Autowired
    private AirspaceRouteMapper airspaceRouteMapper;

    @Override
    public IPage<AirspaceRouteEntity> getAirspaceRoutesPage(AirspaceRouteQuery query) {
        IPage<AirspaceRouteEntity> page = new Page<>(query.getPage(), query.getSize());
        MPJLambdaWrapper<AirspaceRouteEntity> mpjlambdaWrapper = new MPJLambdaWrapper<AirspaceRouteEntity >()
                .like(query.getStartAirport()!=null,AirspaceRouteEntity::getStartAirport, query.getStartAirport())
                .like(query.getEndAirport()!=null,AirspaceRouteEntity::getEndAirport, query.getEndAirport())
                .like(query.getDirection()!=null,AirspaceRouteEntity::getDirection, query.getDirection())
                .like(query.getType()!=null,AirspaceRouteEntity::getType, query.getType())
                .eq(query.getWidth()!=null,AirspaceRouteEntity::getWidth, query.getWidth())
                .selectAll(AirspaceRouteEntity.class);
        IPage<AirspaceRouteEntity> page1 = this.page(page, mpjlambdaWrapper);
        return page1;
    }

    @Override
    public List<AirspaceRouteEntity> getAirspaceRoutesList(AirspaceRouteQuery query) {
        MPJLambdaWrapper<AirspaceRouteEntity> mpjlambdaWrapper = new MPJLambdaWrapper<AirspaceRouteEntity >()
                .like(query.getStartAirport()!=null,AirspaceRouteEntity::getStartAirport, query.getStartAirport())
                .like(query.getEndAirport()!=null,AirspaceRouteEntity::getEndAirport, query.getEndAirport())
                .like(query.getDirection()!=null,AirspaceRouteEntity::getDirection, query.getDirection())
                .like(query.getType()!=null,AirspaceRouteEntity::getType, query.getType())
                .eq(query.getWidth()!=null,AirspaceRouteEntity::getWidth, query.getWidth())
                .selectAll(AirspaceRouteEntity.class);
        List<AirspaceRouteEntity> list = airspaceRouteMapper.selectList(mpjlambdaWrapper);
        return list;
    }

    @Override
    public AirspaceRouteEntity getInfoById(String id) {
        if (id != null) {
            AirspaceRouteEntity airspaceRouteEntity = airspaceRouteMapper.selectById(id);
            return airspaceRouteEntity;
        }
        return null;
    }

    @Override
    public int saveAirspaceRoute(AirspaceRouteEntity airspaceRoute) {
        if (airspaceRoute != null) {
            int insert = airspaceRouteMapper.insert(airspaceRoute);
            return insert;
        }
        return 0;
    }

    @Override
    public int updateAirspaceRoute(AirspaceRouteEntity airspaceRoute) {
        if (airspaceRoute != null) {
            int update = airspaceRouteMapper.updateById(airspaceRoute);
            return update;
        }
        return 0;
    }

    @Override
    public String importAirspaceRoute(List<AirspaceRouteEntity> list, boolean updateSupport, String operName) {
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        try {
            int successNum = 0;
            if (CollectionUtils.isNotEmpty(list)) {
                for (AirspaceRouteEntity entity : list) {
                    successNum= airspaceRouteMapper.insert(entity);
                }
            }
            successMsg.append("操作成功");
        }catch (Exception e){
            failureMsg.append("操作失败");
            throw new ServiceException(failureMsg.toString());
        }

        return successMsg.toString();
    }
}