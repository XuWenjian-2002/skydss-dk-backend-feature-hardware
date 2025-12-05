package com.skydss.flightcontrol.service;

import com.skydss.flightcontrol.domain.request.GimbalRequest;

public interface IGimbalService {

    String reset(String sn);

    String exitDirection(String sn);

    String direction(GimbalRequest request);
}