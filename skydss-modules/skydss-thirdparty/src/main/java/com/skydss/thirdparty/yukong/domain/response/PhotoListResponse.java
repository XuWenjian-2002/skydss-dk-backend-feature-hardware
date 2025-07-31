package com.skydss.thirdparty.yukong.domain.response;

import com.skydss.thirdparty.yukong.domain.dto.PhotoItemDto;
import lombok.Data;

import java.util.List;

/**
 * 获取任务照片列表的响应数据
 */
@Data
public class PhotoListResponse {
    private int state;
    private int totalNum;
    private List<PhotoItemDto> content;
}
