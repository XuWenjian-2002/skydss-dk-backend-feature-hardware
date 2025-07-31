package com.skydss.debugdemo.service;

import com.skydss.debugdemo.component.mqtt.MqttPublisher;
import com.skydss.debugdemo.component.mqtt.MqttReply;
import com.skydss.debugdemo.component.mqtt.ServicesMethodEnum;
import com.skydss.debugdemo.component.mqtt.common.ChannelName;
import com.skydss.debugdemo.component.mqtt.model.DockModeCodeEnum;
import com.skydss.debugdemo.component.mqtt.model.TopicRequestsRequest;
import com.skydss.debugdemo.component.mqtt.model.TopicServicesRequest;
import com.skydss.debugdemo.component.mqtt.model.TopicServicesResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class RemoteDebugService {

    @Autowired
    private MqttPublisher mqttPublisher;

    @Autowired
    private DevicePropertyService devicePropertyService;

    /**
     * 调试模式开启
     * @param request  data
     * @param headers   The headers for a {@link Message}.
     * @return events_reply
     */
    @ServiceActivator(inputChannel = ChannelName.INBOUND_SERVICES_REMOTE_DEBUG, outputChannel = ChannelName.OUTBOUND_SERVICES)
    public TopicServicesResponse<MqttReply> debugModeOpen(
            TopicServicesRequest request, MessageHeaders headers) {

        HashMap<String, Object> data = new HashMap<>();

        data.put("result", 0);
        data.put("output", Map.of("status", "ok")
        );

        TopicRequestsRequest<Object> topicRequestsRequest = new TopicRequestsRequest<>()
                .setBid(request.getBid())
                .setTid(request.getTid())
                .setTimestamp(System.currentTimeMillis())
                .setGateway("DJIDOCK789456123")
                .setMethod(request.getMethod())
                .setData(data);

        mqttPublisher.publish("thing/product/DJIDOCK789456123/services_reply", 0,topicRequestsRequest);

        String method = request.getMethod();
        ServicesMethodEnum servicesMethodEnum = ServicesMethodEnum.find(method);

        switch (servicesMethodEnum) {
            case DEBUG_MODE_OPEN:
                System.out.println("RemoteDebugService.debugModeOpen");
                devicePropertyService.stopOsdDock();
                devicePropertyService.startOsdDock(DockModeCodeEnum.REMOTE_DEBUGGING);
                break;
            case DEBUG_MODE_CLOSE:
                System.out.println("RemoteDebugService.debugModeClose");
                devicePropertyService.stopOsdDock();
                devicePropertyService.startOsdDock(DockModeCodeEnum.IDLE);
                break;
            case SUPPLEMENT_LIGHT_OPEN:
                System.out.println("RemoteDebugService.supplementLightOpen");
                break;
            case SUPPLEMENT_LIGHT_CLOSE:
                System.out.println("RemoteDebugService.supplementLightClose");
                break;
            case BATTERY_MAINTENANCE_SWITCH:
                System.out.println("RemoteDebugService.batteryMaintenanceSwitch");
                break;
            case AIR_CONDITIONER_MODE_SWITCH:
                System.out.println("RemoteDebugService.airConditionerModeSwitch");
                break;
            case ALARM_STATE_SWITCH:
                System.out.println("RemoteDebugService.alarmStateSwitch");
                break;
            case BATTERY_STORE_MODE_SWITCH:
                System.out.println("RemoteDebugService.batteryStoreModeSwitch");
                break;
            case DEVICE_REBOOT:
                System.out.println("RemoteDebugService.deviceReboot");
                break;
            case DRONE_OPEN:
                System.out.println("RemoteDebugService.droneOpen");
                break;
            case DRONE_CLOSE:
                System.out.println("RemoteDebugService.droneClose");
                break;
            case DEVICE_FORMAT:
                System.out.println("RemoteDebugService.deviceFormat");
                break;
            case DRONE_FORMAT:
                System.out.println("RemoteDebugService.droneFormat");
                break;
            case COVER_OPEN:
                System.out.println("RemoteDebugService.coverOpen");
                break;
            case COVER_CLOSE:
                System.out.println("RemoteDebugService.coverClose");
                break;
            case CHARGE_OPEN:
                System.out.println("RemoteDebugService.chargeOpen");
                break;
            case CHARGE_CLOSE:
                System.out.println("RemoteDebugService.chargeClose");
                break;
            case SDR_WORKMODE_SWITCH:
                System.out.println("RemoteDebugService.sdrWorkmodeSwitch");
                break;
            case ESIM_ACTIVATE:
                System.out.println("RemoteDebugService.esimActivate");
                break;
            case SIM_SLOT_SWITCH:
                System.out.println("RemoteDebugService.simSlotSwitch");
                break;
            case ESIM_OPERATOR_SWITCH:
                System.out.println("RemoteDebugService.esimOperatorSwitch");
                break;
            case COVER_FORCE_CLOSE:
                System.out.println("RemoteDebugService.coverForceClose");
                break;
            default:

        }

        return null;
    }


}
