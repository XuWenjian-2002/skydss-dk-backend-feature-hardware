package com.skydss.debugdemo.component.mqtt;

import com.skydss.debugdemo.component.mqtt.common.TopicConst;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;


/**
 * @author sean
 * @version 1.7
 * @date 2023/5/24
 */
@Component
public class RequestsSubscribe {

    public static final String TOPIC = TopicConst.THING_MODEL_PRE + TopicConst.PRODUCT + "%s" + TopicConst.REQUESTS_SUF + TopicConst._REPLY_SUF;

    @Resource
    private IMqttTopicService topicService;

    public void subscribe(String gatewaySn) {
        topicService.subscribe(String.format(TOPIC, gatewaySn));
    }

    public void unsubscribe(String gatewaySn) {
        topicService.unsubscribe(String.format(TOPIC, gatewaySn));
    }
}
