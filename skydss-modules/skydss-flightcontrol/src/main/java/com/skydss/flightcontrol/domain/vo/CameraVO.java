package com.skydss.flightcontrol.domain.vo;

import lombok.Builder;
import lombok.Data;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-08-05
 */
@Data
@Builder
public class CameraVO {

    /**
     * 唯一识别码
     */
    private String sn;

    /**
     * 镜头类型
     */
    private String type;

    /**
     * 清晰度
     */
    private Integer clarity;

    /**
     * 模式
     */
    private Integer mode;
}
