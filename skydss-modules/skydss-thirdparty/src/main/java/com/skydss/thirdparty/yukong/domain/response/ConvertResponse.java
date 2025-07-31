package com.skydss.thirdparty.yukong.domain.response;

import lombok.Data;

@Data
public class ConvertResponse {
    private Integer state;
    private String message;
    private String content;
}