package com.skydss.flightservice.service.impl;

import com.skydss.flightservice.domain.entity.Airline;
import com.skydss.flightservice.mapper.AirlineMapper;
import com.skydss.flightservice.mapper.ProjectMapper;
import com.skydss.flightservice.service.IAirlineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AirlineServiceImpl implements IAirlineService {

    @Autowired
    private AirlineMapper airlineMapper;

    @Override
    public Airline getAirLineByAirlineId(String airlineId) {
        return airlineMapper.getAirLineByAirlineId(airlineId);
    }

    @Override
    public int insertAirLine(Airline airline) {
        return airlineMapper.insertAirLine(airline);
    }
}
