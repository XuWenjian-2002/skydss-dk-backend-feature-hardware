package com.skydss.dataaccess.dji.livestream.model.receiver;

import com.dji.sdk.cloudapi.livestream.VideoTypeEnum;
import lombok.Data;

import java.util.List;

@Data
public class CapacityVideoReceiver {

    private String videoIndex;

    private VideoTypeEnum videoType;

    private List<VideoTypeEnum> switchableVideoTypes;
}
