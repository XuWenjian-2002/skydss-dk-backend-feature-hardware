package com.skydss.thirdparty.yukong.domain.request;

import lombok.Data;

@Data
public class UpdateLiveRequest {
    private String boxSn;
    private String pushUrl;

    public UpdateLiveRequest(String boxSn, String pushUrl) {
        this.boxSn = boxSn;
        this.pushUrl = pushUrl;
    }
}
