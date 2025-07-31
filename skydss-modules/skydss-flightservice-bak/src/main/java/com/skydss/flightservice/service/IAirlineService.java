package com.skydss.flightservice.service;

import com.skydss.flightservice.domain.entity.Airline;
import com.skydss.flightservice.domain.entity.AirlineFolder;
import com.skydss.flightservice.domain.entity.Project;

public interface IAirlineService {
    public Airline getAirLineByAirlineId(String airlineId);

    public int insertAirLine(Airline airline);

//    public AirlineFolder getFolderByProjectId(String projectId);

}
