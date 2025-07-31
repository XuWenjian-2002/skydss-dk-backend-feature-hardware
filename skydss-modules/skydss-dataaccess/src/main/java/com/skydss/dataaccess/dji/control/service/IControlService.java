package com.skydss.dataaccess.dji.control.service;

import com.dji.sdk.common.HttpResultResponse;
import com.skydss.dataaccess.dji.control.model.enums.DroneAuthorityEnum;
import com.skydss.dataaccess.dji.control.model.param.*;

/**
 * @version 1.2
 */
public interface IControlService {

    /**
     * Handle progress result notifications for fly to target point.
     * @param receiver
     * @param headers
     * @return
     */
//    CommonTopicReceiver handleFlyToPointProgress(CommonTopicReceiver receiver, MessageHeaders headers);

    /**
     * 控制飞机一键起飞
     * @param sn
     * @param param
     * @return
     */
    HttpResultResponse takeoffToPoint(String sn, TakeoffToPointParam param);

    /**
     * 控制飞机flyto 飞向目标点
     * @param sn
     * @param param
     * @return
     */
    HttpResultResponse flyToPoint(String sn, FlyToPointParam param);

    /**
     * 更新 flyto 目标点
     * @param sn
     * @param param
     * @return
     */
    HttpResultResponse flyToPointUpdate(String sn, FlyToPointParamUpdate param);

    /**
     * 结束 flyto 飞向目标点任务
     * @param sn
     * @return
     */
    HttpResultResponse flyToPointStop(String sn);

    /**
     * 飞行控制权抢夺或负载控制权抢夺
     * @param sn
     * @param authority
     * @param param
     * @return
     */
    HttpResultResponse seizeAuthority(String sn, DroneAuthorityEnum authority, DronePayloadParam param);

    /**
     * 负载控制通用方法
     * @param param
     * @return
     */
    HttpResultResponse payloadCommands(PayloadCommandsParam param) throws Exception;
}
