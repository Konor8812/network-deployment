package com.illia.network.controller;

import com.illia.network.model.dto.request.RegisterNewDeviceRequest;
import com.illia.network.model.dto.response.GetDeviceInfoResponse;
import com.illia.network.model.dto.response.GetDeviceTopologyResponse;
import com.illia.network.model.dto.response.GetDevicesResponse;
import com.illia.network.model.dto.response.RegisterNewDeviceResponse;
import com.illia.network.service.DeviceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService service;

    @PostMapping("")
    public RegisterNewDeviceResponse registerNewDevice(@RequestBody @Valid RegisterNewDeviceRequest request) {
        return service.registerNewDevice(request);
    }

    @GetMapping("")
    public GetDevicesResponse getAllDevices() {
        return service.getAllDevices();
    }

    @GetMapping("/{macAddress}")
    public GetDeviceInfoResponse getDeviceInfoByMacAddress(@PathVariable String macAddress) {
        return service.getDeviceInfoByMacAddress(macAddress);
    }

    @GetMapping("/topology")
    public GetDeviceTopologyResponse getAllDevicesInTopology() {
        return service.getAllDevicesInTopology();
    }

    @GetMapping("/topology/{macAddress}")
    public GetDeviceTopologyResponse getDeviceTopologyFromRoot(@PathVariable String macAddress) {
        return service.getDeviceTopologyFromRoot(macAddress);
    }
}

