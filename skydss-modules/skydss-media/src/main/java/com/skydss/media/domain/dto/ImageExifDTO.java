package com.skydss.media.domain.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ImageExifDTO {

    private String device;       // 拍摄设备
    private LocalDateTime shootTime;      // 拍摄时间
    private Double latitude;     // 纬度（十进制）
    private Double longitude;    // 经度（十进制）
}
