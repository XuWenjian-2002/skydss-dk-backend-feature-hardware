package com.skydss.dataaccess.dji.livestream.service;

import com.skydss.dataaccess.dji.livestream.model.dto.CapacityCameraDTO;
import com.skydss.dataaccess.dji.livestream.model.receiver.CapacityCameraReceiver;

import java.util.List;

/**
 * @author yuejh
 * @date 2025/3/10
 */

public interface ICapacityCameraService {

    /**
     * 根据设备序列号查询该设备可直播的所有摄像头数据。
     * @param deviceSn
     * @return
     */
    List<CapacityCameraDTO> getCapacityCameraByDeviceSn(String deviceSn);

    /**
     * 根据设备sn删除该摄像头的直播能力数据。
     * @param deviceSn
     * @return
     */
    Boolean deleteCapacityCameraByDeviceSn(String deviceSn);

    /**
     * 保存摄像头的直播能力数据。
     * @param capacityCameraReceivers
     * @param deviceSn
     */
    void saveCapacityCameraReceiverList(List<CapacityCameraReceiver> capacityCameraReceivers, String deviceSn);

    /**
     * 将接收到的摄像机功能对象转换为摄像机数据传输对象。
     * @param receiver
     * @return
     */
    CapacityCameraDTO receiver2Dto(CapacityCameraReceiver receiver);
}
