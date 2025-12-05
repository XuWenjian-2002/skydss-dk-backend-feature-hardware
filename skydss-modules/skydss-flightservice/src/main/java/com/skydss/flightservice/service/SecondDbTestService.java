package com.skydss.flightservice.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skydss.common.datasource.annotation.Slave;
import com.skydss.flightservice.domain.entity.TelemetryEntity;
import com.skydss.flightservice.mapper.TelemetryMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class SecondDbTestService extends ServiceImpl<TelemetryMapper, TelemetryEntity> {
    @Resource
    private TelemetryMapper telemetryMapper;

    @Slave
    public TelemetryEntity getByIdFromSecondDb(Long id) {
        return telemetryMapper.selectById(id);
    }
}
