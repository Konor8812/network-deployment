package com.illia.network.model.dto.request;

import com.illia.network.model.enums.DeviceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegisterNewDeviceRequest(
        @NotNull(message = "deviceType is required") DeviceType deviceType,
        @NotBlank(message = "macAddress is required") String macAddress,
        String uplinkMacAddress) {
}
