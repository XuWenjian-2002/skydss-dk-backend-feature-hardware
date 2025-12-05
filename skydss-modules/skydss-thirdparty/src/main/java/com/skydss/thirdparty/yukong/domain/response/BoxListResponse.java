package com.skydss.thirdparty.yukong.domain.response;

import com.skydss.thirdparty.yukong.domain.dto.BoxDto;
import lombok.Data;

import java.util.ArrayList;

@Data
public class BoxListResponse {
    private Integer state;
    private String message;
    private Integer totalNum;
    private ArrayList<BoxDto> content;
}