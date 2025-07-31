package com.skydss.dataaccess.dji.livestream.model.dto;

import com.skydss.dataaccess.dji.manage.model.dto.CapacityCameraDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CapacityDeviceDTO {

    private String sn;

    private String name;

    private List<CapacityCameraDTO> camerasList;
}