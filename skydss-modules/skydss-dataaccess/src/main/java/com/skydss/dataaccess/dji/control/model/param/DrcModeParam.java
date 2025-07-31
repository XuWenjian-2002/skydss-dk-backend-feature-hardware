package com.skydss.dataaccess.dji.control.model.param;

import com.skydss.common.redis.constant.RedisConst;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Range;

/**
 * DrcModeParam类用于封装DRC模式参数
 * 它包含了客户端ID、对接序列号、过期时间和设备信息等属性
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DrcModeParam {

    /**
     * 客户端ID，可自定义的 MQTT 客户端 ID。建议使用设备的 SN 码，也可以与具有语义的前缀组合，例如，drc-4J4R101
     * 该字段不能为空
     */
    @NotBlank
    private String clientId;

    /**
     * 该字段不能为空
     */
    @NotBlank
    private String dockSn;

    /**
     * 认证信息过期时间.在有效期内认证信息可以重复使用，另外认证信息过期后，并不会影响已建立连接的设备.
     * 单位为秒，默认值为RedisConst.DRC_MODE_ALIVE_SECOND常量的值
     * 过期时间的取值范围为1800到86400秒
     */
    @Range(min = 1800, max = 86400)
    @Builder.Default
    private long expireSec = RedisConst.DRC_MODE_ALIVE_SECOND;

    /**
     * 设备信息参数，用于描述设备的DRC信息
     * 该字段使用DeviceDrcInfoParam类进行封装，默认值为一个新的DeviceDrcInfoParam实例
     */
    @Valid
    @Builder.Default
    private DeviceDrcInfoParam deviceInfo = new DeviceDrcInfoParam();
}

