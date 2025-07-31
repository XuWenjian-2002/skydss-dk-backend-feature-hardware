package com.skydss.dataaccess.dji.livestream.service;

import com.skydss.dataaccess.dji.livestream.model.dto.CapacityVideoDTO;
import com.skydss.dataaccess.dji.livestream.model.receiver.CapacityVideoReceiver;

public interface ICameraVideoService {

    /**
     * 将接收到的镜头能力对象转换为镜头数据传输对象。
     * @param receiver
     * @return  data transfer object
     */
    CapacityVideoDTO receiver2Dto(CapacityVideoReceiver receiver);
}
