package com.skydss.dataaccess.dji.manage.model.dto;

import com.dji.sdk.cloudapi.device.ControlSourceEnum;
import com.dji.sdk.cloudapi.device.DeviceDomainEnum;
import com.dji.sdk.cloudapi.device.DeviceSubTypeEnum;
import com.dji.sdk.cloudapi.device.DeviceTypeEnum;
import com.dji.sdk.cloudapi.tsa.DeviceIconUrl;
import com.skydss.dataaccess.dji.manage.model.enums.DeviceFirmwareStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author sean.zhou
 * @date 2021/11/19
 * @version 0.1
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DeviceDTO {

    /**
     * 设备的唯一序列号。
     */
    private String deviceSn;

    /**
     * 设备名称。
     */
    private String deviceName;

    /**
     * 工作空间的唯一标识符。
     */
    private String workspaceId;

    /**
     * 控制源的枚举类型，表示设备的控制来源。
     */
    private ControlSourceEnum controlSource;

    /**
     * 设备的描述信息。
     */
    private String deviceDesc;

    /**
     * 子设备的序列号。
     */
    private String childDeviceSn;

    /**
     * 设备所属领域的枚举类型。
     */
    private DeviceDomainEnum domain;

    /**
     * 设备类型的枚举类型。
     */
    private DeviceTypeEnum type;

    /**
     * 设备子类型的枚举类型。
     */
    private DeviceSubTypeEnum subType;

    /**
     * 设备负载信息的列表，包含多个 DevicePayloadDTO 对象。
     */
    private List<DevicePayloadDTO> payloadsList;

    /**
     * 设备图标的 URL 信息。
     */
    private DeviceIconUrl iconUrl;

    /**
     * 设备的状态，布尔值表示是否在线或可用。
     */
    private Boolean status;

    /**
     * 设备的绑定状态，布尔值表示是否已绑定。
     */
    private Boolean boundStatus;

    /**
     * 设备最后一次登录的时间。
     */
    private LocalDateTime loginTime;

    /**
     * 设备绑定的时间。
     */
    private LocalDateTime boundTime;

    /**
     * 设备的昵称。
     */
    private String nickname;

    /**
     * 用户的唯一标识符，表示设备所属的用户。
     */
    private String userId;

    /**
     * 设备的固件版本号。
     */
    private String firmwareVersion;

    /**
     * 工作空间的名称。
     */
    private String workspaceName;

    /**
     * 子设备的 DeviceDTO 对象。
     */
    private DeviceDTO children;

    /**
     * 固件状态的枚举类型，表示固件的当前状态。
     */
    private DeviceFirmwareStatusEnum firmwareStatus;

    /**
     * 固件更新的进度，整数值表示百分比。
     */
    private Integer firmwareProgress;

    /**
     * 父设备的序列号。
     */
    private String parentSn;

    /**
     * 设备的物模型版本号。
     */
    private String thingVersion;
}