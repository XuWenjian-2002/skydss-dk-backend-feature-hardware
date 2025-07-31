package com.skydss.dataaccess.dji.manage.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AirportVo {
    /**
     * 设备的唯一序列号。
     */
    private String sn;

    private Float latitude;

    private Float longitude;


}
