package com.skydss.dataaccess.dji.livestream.model.receiver;

import com.dji.sdk.cloudapi.device.PayloadIndex;
import lombok.Data;

import java.util.List;

/**
 * @author yuejh
 * @date 2025/3/10
 */
@Data
public class CapacityCameraReceiver {

    private Integer availableVideoNumber;

    private Integer coexistVideoNumberMax;

    private PayloadIndex cameraIndex;

    private List<CapacityVideoReceiver> videoList;

}