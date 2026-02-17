package com.illia.network.model.dto;

import com.illia.network.model.enums.DeviceType;

public record DeviceDTO(Long id,
                        DeviceType type,
                        String macAddress,
                        String uplinkMacAddress) {
}
