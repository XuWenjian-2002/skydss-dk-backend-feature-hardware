package com.skydss.dataaccess.component.mqtt.model;

import java.util.Arrays;
import java.util.regex.Pattern;

/**
 * @author sean
 * @version 1.3
 * @date 2022/10/28
 */
public enum CloudApiTopicEnum {

    STATUS(Pattern.compile("^sys/product/[A-Za-z0-9]/status$"), ChannelName.INBOUND_STATUS),

    STATE(Pattern.compile("^thing/product/[A-Za-z0-9]/state$"), ChannelName.INBOUND_STATE),

    OSD(Pattern.compile("^thing/product/[A-Za-z0-9]/osd$"), ChannelName.INBOUND_OSD),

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
