package com.skydss.dataaccess.dji.livestream.service.impl;

import com.dji.sdk.cloudapi.livestream.VideoTypeEnum;
import com.skydss.dataaccess.dji.livestream.model.receiver.CapacityVideoReceiver;
import com.skydss.dataaccess.dji.livestream.model.dto.CapacityVideoDTO;
import com.skydss.dataaccess.dji.livestream.service.ICameraVideoService;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CameraVideoServiceImpl implements ICameraVideoService {
    /**
     * 将CapacityVideoReceiver对象转换为CapacityVideoDTO对象
     * 此方法主要用于封装视频相关信息，以便于传输或进一步处理
     *
     * @param receiver CapacityVideoReceiver对象，包含视频接收器的信息如果为null，则返回null
     * @return CapacityVideoDTO对象，包含从接收器提取的视频信息如果输入为null，则返回null
     */
    @Override
    public CapacityVideoDTO receiver2Dto(CapacityVideoReceiver receiver) {
        // 检查输入的receiver是否为null
        if (null == receiver) {
            return null;
        }
        // 使用Builder模式构建CapacityVideoDTO对象，初始化必要字段
        CapacityVideoDTO.CapacityVideoDTOBuilder builder = CapacityVideoDTO.builder()
                .id(UUID.randomUUID().toString()) // 为每个视频DTO生成唯一的ID
                .index(receiver.getVideoIndex()) // 设置视频索引
                .type(receiver.getVideoType().getType()); // 设置视频类型
        // 检查receiver中的可切换视频类型是否为空
        if (null != receiver.getSwitchableVideoTypes()) {
            // 如果不为空，将可切换视频类型的列表映射并设置到builder中
            builder.switchVideoTypes(receiver.getSwitchableVideoTypes().stream()
                    .map(VideoTypeEnum::getType).collect(Collectors.toList()));
        }
        // 完成CapacityVideoDTO对象的构建并返回
        return builder.build();
    }
}
