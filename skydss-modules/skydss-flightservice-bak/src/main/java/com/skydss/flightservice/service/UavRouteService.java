package com.skydss.flightservice.service;


import com.skydss.flightservice.domain.entity.wayline.UavRouteReq;

public interface UavRouteService {

    /**
     * 编辑kmz文件
     */
    void updateKmz(UavRouteReq uavRouteReq);

    /**
     * 生成kmz文件(带航点)
     */
    void buildKmz(UavRouteReq uavRouteReq);
}
