package com.skydss.thirdparty.yukong.domain.request;

import lombok.Data;

@Data
public class GetTaskPhotosRequest {
    private final long taskId;
    private final int pageIndex;
    private final int pageSize;

    public GetTaskPhotosRequest(long taskId, int pageIndex, int pageSize) {
        this.taskId = taskId;
        this.pageIndex = pageIndex;
        this.pageSize = pageSize;
    }
}
