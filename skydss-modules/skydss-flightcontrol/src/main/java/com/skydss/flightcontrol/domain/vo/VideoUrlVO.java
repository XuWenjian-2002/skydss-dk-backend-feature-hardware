package com.skydss.flightcontrol.domain.vo;

import lombok.Data;

@Data
public class VideoUrlVO {

    /**
     * 唯一识别码
     */
    private String sn;

    /**
     * 地址
     */
    private String url;

    /**
     * 位置
     */
    private String location;

}
