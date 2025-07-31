package com.skydss.dataaccess.dji.livestream.model.receiver;

import lombok.Data;

import java.util.List;

/**
 * @author yuejh
 * @date 2025/3/10
 */
@Data
public class CapacityDeviceReceiver {

    private String sn;

    private Integer availableVideoNumber;

    private Integer coexistVideoNumberMax;

    private List<CapacityCameraReceiver> cameraList;

}