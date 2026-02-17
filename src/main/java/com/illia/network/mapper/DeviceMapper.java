package com.illia.network.mapper;


import com.illia.network.model.dto.DeviceDTO;
import com.illia.network.model.entity.Device;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DeviceMapper {

    @Mapping(source = "uplink.macAddress", target = "uplinkMacAddress")
    DeviceDTO toDTO(Device device);

}

