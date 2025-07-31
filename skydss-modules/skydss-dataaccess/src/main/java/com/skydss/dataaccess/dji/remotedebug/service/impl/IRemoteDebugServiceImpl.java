package com.skydss.dataaccess.dji.remotedebug.service.impl;

import com.dji.sdk.cloudapi.debug.DebugMethodEnum;
import com.dji.sdk.cloudapi.debug.api.AbstractDebugService;
import com.dji.sdk.cloudapi.wayline.api.AbstractWaylineService;
import com.dji.sdk.common.HttpResultResponse;
import com.dji.sdk.common.SDKManager;
import com.dji.sdk.mqtt.services.ServicesReplyData;
import com.dji.sdk.mqtt.services.TopicServicesResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skydss.dataaccess.dji.remotedebug.model.enums.RemoteDebugMethodEnum;
import com.skydss.dataaccess.dji.remotedebug.model.param.RemoteDebugParam;
import com.skydss.dataaccess.dji.control.service.impl.RemoteDebugHandler;
import com.skydss.dataaccess.dji.manage.service.IDeviceRedisService;
import com.skydss.dataaccess.dji.remotedebug.service.IRemoteDebugService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 *
 */
@Service
@Slf4j
public class IRemoteDebugServiceImpl implements IRemoteDebugService {

    @Autowired
    private IDeviceRedisService deviceRedisService;

    @Autowired
    private AbstractDebugService abstractDebugService;

    @Autowired
    @Qualifier("SDKWaylineService")
    private AbstractWaylineService abstractWaylineService;

    @Autowired
    private ObjectMapper mapper;

    /**
     * 控制机场远程调试的公共方法
     * 本方法根据提供的序列号、控制方法和参数，检查设备在线状态，并调用相应的方法来控制机场远程调试
     * 机场重启、飞行器开机、飞行器关机、飞行器数据格式化、机场数据格式化、打开舱盖、关闭舱盖、推杆展开、
     * 推杆闭合、打开充电、关闭充电、eSIM 激活、eSIM 的运营商切换进
     *
     * @param sn 设备的唯一序列号，用于识别和操作特定设备
     * @param controlMethodEnum 控制方法枚举，指定要执行的远程调试方法
     * @param param 远程调试参数，包含执行特定方法所需的具体参数
     * @return 返回一个HttpResultResponse对象，表示执行结果和可能的错误信息
     */
    @Override
    public HttpResultResponse remoteDebugDock(String sn, RemoteDebugMethodEnum controlMethodEnum, RemoteDebugParam param) {
        // 获取调试方法枚举，用于后续的具体方法调用
        DebugMethodEnum methodEnum = controlMethodEnum.getDebugMethodEnum();
        // 执行调试条件检查，确保设备状态和参数符合远程调试的要求
        RemoteDebugHandler data = checkDebugCondition(sn, param, controlMethodEnum);

        // 检查设备是否在线，如果设备不在线，则返回错误信息
        boolean isExist = deviceRedisService.checkDeviceOnline(sn);
        if (!isExist) {
            return HttpResultResponse.error("The dock is offline.");
        }

        // 根据控制方法枚举，调用相应的服务方法
        TopicServicesResponse response;
        switch (controlMethodEnum) {
            case RETURN_HOME:
                // 调用回家方法
                response = abstractWaylineService.returnHome(SDKManager.getDeviceSDK(sn));
                break;
            case RETURN_HOME_CANCEL:
                // 调用取消回家方法
                response = abstractWaylineService.returnHomeCancel(SDKManager.getDeviceSDK(sn));
                break;
            default:
                // 调用通用远程调试方法，传入具体的方法和参数
                response = abstractDebugService.remoteDebug(SDKManager.getDeviceSDK(sn), methodEnum,
                        Objects.nonNull(methodEnum.getClazz()) ? mapper.convertValue(data, methodEnum.getClazz()) : null);
        }

        // 解析服务响应，如果执行失败，返回具体的错误信息
        ServicesReplyData serviceReply = (ServicesReplyData) response.getData();
        if (!serviceReply.getResult().isSuccess()) {
            return HttpResultResponse.error(serviceReply.getResult());
        }

        // 如果执行成功，返回成功响应
        return HttpResultResponse.success();
    }

    /**
     * 检查远程调试的条件是否满足，并返回相应的处理器
     *
     * @param sn 设备序列号，用于标识特定的设备
     * @param param 远程调试参数，包含执行特定方法所需的参数信息
     * @param controlMethodEnum 控制方法枚举，指定要执行的远程调试方法
     * @return 返回一个RemoteDebugHandler实例，用于处理远程调试请求
     */
    private RemoteDebugHandler checkDebugCondition(String sn, RemoteDebugParam param, RemoteDebugMethodEnum controlMethodEnum) {
//        检查 controlMethodEnum.getClazz() 是否为非空，如果非空，则尝试将 param 转换为对应的类实例。
//        如果 param 为 null，则创建一个默认的对象实例（new Object()）作为转换源。
//        如果 controlMethodEnum.getClazz() 为空，则直接创建一个新的 RemoteDebugHandler 实例。
        RemoteDebugHandler handler = Objects.nonNull(controlMethodEnum.getClazz()) ?
                mapper.convertValue(
                        Objects.nonNull(param) ? param : new Object(), controlMethodEnum.getClazz()
                )
                : new RemoteDebugHandler();

        // 检查创建的处理器是否可以发布给指定设备序列号的设备
        if (!handler.canPublish(sn)) {
            // 如果不能发布，抛出运行时异常，表明当前设备状态不支持此功能
            throw new RuntimeException("The current state of the dock does not support this function.");
        }

        // 返回创建的RemoteDebugHandler实例
        return handler;
    }
}
