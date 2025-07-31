package com.skydss.dataaccess.dji.control.model.param;

import lombok.Data;
import org.hibernate.validator.constraints.Range;

/**
 * DeviceDrcInfoParam 类用于封装设备DRC相关的参数信息。
 */
@Data
public class DeviceDrcInfoParam {

    // 设置 OSD 上报频率，范围为 1 到 30，默认值为 10 "unit_name":"赫兹 / Hz"
    @Range(min = 1, max = 30)
    private Integer osdFrequency = 10;

    // 设置 HSI 上报频率，范围为 1 到 30，默认值为 1 "unit_name":"赫兹 / Hz"
    @Range(min = 1, max = 30)
    private Integer hsiFrequency = 1;
}
