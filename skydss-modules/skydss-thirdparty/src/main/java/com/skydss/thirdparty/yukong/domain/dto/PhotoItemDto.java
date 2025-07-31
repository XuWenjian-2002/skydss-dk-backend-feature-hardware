package com.skydss.thirdparty.yukong.domain.dto;

import lombok.Data;

@Data
public class PhotoItemDto {
    private long photoId;
    private int mediaType;
    private double lng;
    private double lat;
    private double height;
    private double pitch;
    private String boxSn;
    private long taskId;
    private long fileSize;
    private String fileMd5;
    private String imgUrl;
    private long timeStamp;
}
