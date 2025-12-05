package com.skydss.flightservice.service;

import com.skydss.flightservice.domain.request.DroneAirlineChangeRequest;

public interface IFlightControlService {

    String droneAirlineChange(DroneAirlineChangeRequest request, String ipAddr);

}