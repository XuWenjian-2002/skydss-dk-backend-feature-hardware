package com.skydss.debugdemo.component.mqtt.common;

import java.util.Arrays;
import java.util.regex.Pattern;

import static com.skydss.debugdemo.component.mqtt.common.TopicConst.*;

/**
 * @author sean
 * @version 1.3
 * @date 2022/10/28
 */
public enum CloudApiTopicEnum {

    //thing/product/{gateway_sn}/requests_reply
    REQUESTS_REPLY(Pattern.compile("^" + THING_MODEL_PRE + PRODUCT + REGEX_SN + REQUESTS_SUF + _REPLY_SUF + "$"), ChannelName.INBOUND_REQUESTS_REPLY),

    STATUS_REPLY(Pattern.compile("^" + BASIC_PRE + PRODUCT + REGEX_SN + STATUS_SUF + _REPLY_SUF + "$"), ChannelName.INBOUND_STATUS_REPLY),

    SERVICES(Pattern.compile("^" + THING_MODEL_PRE + PRODUCT + REGEX_SN + SERVICES_SUF + "$"), ChannelName.INBOUND_SERVICES),

    UNKNOWN(Pattern.compile("^.*$"), ChannelName.DEFAULT);

    private final Pattern pattern;

    private final String beanName;

    CloudApiTopicEnum(Pattern pattern, String beanName) {
        this.pattern = pattern;
        this.beanName = beanName;
    }

    public Pattern getPattern() {
        return pattern;
    }

    public String getBeanName() {
        return beanName;
    }

    public static CloudApiTopicEnum find(String topic) {
        return Arrays.stream(CloudApiTopicEnum.values()).filter(topicEnum -> topicEnum.pattern.matcher(topic).matches()).findAny().orElse(UNKNOWN);
    }
}
