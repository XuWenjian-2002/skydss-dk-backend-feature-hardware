package com.skydss.debugdemo.yukong;

import lombok.Data;

import java.util.List;

@Data
public class BoxListResponse {
    private Integer state;
    private List<BoxListItem> content;
}
