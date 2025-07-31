package com.skydss.flightservice.mapper;

import com.skydss.flightservice.domain.entity.Airline;

public interface AirlineMapper {
    int insertAirLine(Airline airline);

    Airline getAirLineByAirlineId(String airlineId);
}
