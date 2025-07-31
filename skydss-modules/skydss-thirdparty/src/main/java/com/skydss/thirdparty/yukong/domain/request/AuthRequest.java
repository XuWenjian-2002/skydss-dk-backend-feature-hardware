package com.skydss.thirdparty.yukong.domain.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AuthRequest(
        @JsonProperty("accessKeyId") String accessKeyId,
        @JsonProperty("encryptStr") String encryptStr,
        @JsonProperty("timeStamp") long timeStamp
) {}