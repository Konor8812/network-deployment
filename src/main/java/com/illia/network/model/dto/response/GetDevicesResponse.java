package com.illia.network.model.dto.response;

import com.illia.network.model.dto.DeviceDTO;

import java.util.List;

public record GetDevicesResponse(List<DeviceDTO> devices) {
}
