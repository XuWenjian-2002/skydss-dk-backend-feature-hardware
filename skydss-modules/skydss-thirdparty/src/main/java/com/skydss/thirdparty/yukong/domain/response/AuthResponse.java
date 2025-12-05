package com.skydss.thirdparty.yukong.domain.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AuthResponse(
        @JsonProperty("companyId") int companyId,
        @JsonProperty("accessToken") String accessToken
) {}