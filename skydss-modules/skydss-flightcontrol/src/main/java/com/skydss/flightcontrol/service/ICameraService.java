package com.skydss.flightcontrol.service;

import com.skydss.flightcontrol.domain.vo.CameraVO;

public interface ICameraService {

    String mode(String sn, Integer mode);

    String photos(String sn);

    String videoStart(String sn);

    String videoStop(String sn);

    String zoom(String sn, Integer zoom);

    String clarity(String sn, Integer clarity);

    String lens(String sn, String type);

    CameraVO getInfo(String sn);
}