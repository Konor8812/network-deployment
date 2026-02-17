package com.illia.network.service;


import com.illia.network.model.dto.request.RegisterNewDeviceRequest;
import com.illia.network.model.dto.response.GetDeviceInfoResponse;
import com.illia.network.model.dto.response.GetDeviceTopologyResponse;
import com.illia.network.model.dto.response.GetDevicesResponse;
import com.illia.network.model.dto.response.RegisterNewDeviceResponse;

public interface DeviceService {

    RegisterNewDeviceResponse registerNewDevice(RegisterNewDeviceRequest request);

    GetDevicesResponse getAllDevices();

    GetDeviceInfoResponse getDeviceInfoByMacAddress(String macAddress);

    GetDeviceTopologyResponse getAllDevicesInTopology();

    GetDeviceTopologyResponse getDeviceTopologyFromRoot(String macAddress);
}
