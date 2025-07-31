package com.skydss.dataaccess.dji.manage.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AircraftVo {
    /**
     * 设备的唯一序列号。
     */
    private String sn;

    private String parentSn;

    private Double latitude;

    private Double longitude;

    private Double height;

    private String modeCode;

}
