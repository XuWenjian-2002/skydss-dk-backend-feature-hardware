package com.skydss.thirdparty.yukong.domain.request;

import lombok.Data;

@Data
public class UpdateHangarRequest {
    private String hangarId;
    private String hangarName;
    private String boxSn;
    private Integer maxWindSpeed;
    private Float defaultLineHeight;
    private Integer safeRadius;
    private Float maxLineHeight;
    private Float minLineHeight;
    private Double hangarLng;
    private Double hangarLat;
    private Double secondLng;
    private Double secondLat;

    // 构造函数
    public UpdateHangarRequest(String hangarId, String hangarName, String boxSn,
                               Integer maxWindSpeed, Float defaultLineHeight,
                               Integer safeRadius, Float maxLineHeight,
                               Float minLineHeight, Double hangarLng,
                               Double hangarLat, Double secondLng, Double secondLat) {
        this.hangarId = hangarId;
        this.hangarName = hangarName;
        this.boxSn = boxSn;
        this.maxWindSpeed = maxWindSpeed;
        this.defaultLineHeight = defaultLineHeight;
        this.safeRadius = safeRadius;
        this.maxLineHeight = maxLineHeight;
        this.minLineHeight = minLineHeight;
        this.hangarLng = hangarLng;
        this.hangarLat = hangarLat;
        this.secondLng = secondLng;
        this.secondLat = secondLat;
    }
}
