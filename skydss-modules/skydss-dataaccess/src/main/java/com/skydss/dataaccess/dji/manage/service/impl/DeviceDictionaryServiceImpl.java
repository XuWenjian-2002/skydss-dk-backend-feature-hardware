package com.skydss.dataaccess.dji.manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.skydss.dataaccess.dji.manage.dao.IDeviceDictionaryMapper;
import com.skydss.dataaccess.dji.manage.model.dto.DeviceDictionaryDTO;
import com.skydss.dataaccess.dji.manage.service.IDeviceDictionaryService;
import com.skydss.dataaccess.dji.manage.model.entity.DeviceDictionaryEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 设备字典服务实现类，用于处理与设备字典相关的业务逻辑。
 *
 * @author sean.zhou
 * @version 0.1
 * @date 2021/11/15
 */
@Service
@Transactional
public class DeviceDictionaryServiceImpl implements IDeviceDictionaryService {

    @Autowired
    private IDeviceDictionaryMapper mapper; // 注入设备字典数据访问层接口

    /**
     * 根据域、设备类型和子类型获取单个设备字典信息。
     *
     * @param domain    域标识
     * @param deviceType 设备类型
     * @param subType   子类型
     * @return 包含设备字典信息的 Optional 对象，若无匹配结果则返回空 Optional
     */
    @Override
    public Optional<DeviceDictionaryDTO> getOneDictionaryInfoByTypeSubType(Integer domain, Integer deviceType, Integer subType) {
        if (domain == null || deviceType == null || subType == null) {
            return Optional.empty(); // 参数为空时直接返回空 Optional
        }
        return Optional.ofNullable(
                entityConvertToDTO(
                        mapper.selectOne(
                                new LambdaQueryWrapper<DeviceDictionaryEntity>()
                                        .eq(DeviceDictionaryEntity::getDomain, domain) // 等值查询域
                                        .eq(DeviceDictionaryEntity::getDeviceType, deviceType) // 等值查询设备类型
                                        .eq(DeviceDictionaryEntity::getSubType, subType) // 等值查询子类型
                                        .last(" limit 1 "))));// 限制查询结果为一条记录
    }

    /**
     * 将数据库实体对象转换为设备字典传输对象。
     *
     * @param entity 数据库实体对象
     * @return 转换后的设备字典传输对象
     */
    private DeviceDictionaryDTO entityConvertToDTO(DeviceDictionaryEntity entity) {
        DeviceDictionaryDTO.DeviceDictionaryDTOBuilder builder = DeviceDictionaryDTO.builder(); // 创建 DTO 构建器

        if (entity != null) {
            builder.deviceName(entity.getDeviceName()) // 设置设备名称
                    .deviceDesc(entity.getDeviceDesc()) // 设置设备描述
                    .deviceType(entity.getDeviceType()) // 设置设备类型
                    .domain(entity.getDomain()) // 设置域
                    .subType(entity.getSubType()); // 设置子类型
        }
        return builder.build(); // 构建并返回 DTO 对象
    }
}
