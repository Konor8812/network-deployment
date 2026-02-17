package com.illia.network.service.impl;

import com.illia.network.exception.DeviceNotFoundException;
import com.illia.network.exception.DeviceRegistrationException;
import com.illia.network.mapper.DeviceMapper;
import com.illia.network.model.dto.TopologyNode;
import com.illia.network.model.dto.request.RegisterNewDeviceRequest;
import com.illia.network.model.dto.response.GetDeviceInfoResponse;
import com.illia.network.model.dto.response.GetDeviceTopologyResponse;
import com.illia.network.model.dto.response.GetDevicesResponse;
import com.illia.network.model.dto.response.RegisterNewDeviceResponse;
import com.illia.network.model.entity.Device;
import com.illia.network.repository.DeviceRepository;
import com.illia.network.service.DeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository repository;
    private final DeviceMapper mapper;

    @Override
    @Transactional
    public RegisterNewDeviceResponse registerNewDevice(RegisterNewDeviceRequest request) {
        if (repository.existsByMacAddress(request.macAddress())) {
            throw new DeviceRegistrationException("Device with this MAC already exists");
        }

        Device uplink = null;

        if (request.uplinkMacAddress() != null) {
            uplink = repository.findByMacAddress(request.uplinkMacAddress())
                    .orElseThrow(() -> new DeviceRegistrationException("Uplink device not found"));
        }

        var device = Device.builder()
                .type(request.deviceType())
                .macAddress(request.macAddress())
                .uplink(uplink)
                .build();

        repository.save(device);

        return new RegisterNewDeviceResponse(mapper.toDTO(device));
    }

    @Override
    public GetDevicesResponse getAllDevices() {

        var devices = repository.findAll()
                .stream()
                .sorted(Comparator.comparing(this::deviceTypeOrder))
                .map(mapper::toDTO)
                .toList();

        return new GetDevicesResponse(devices);
    }

    private int deviceTypeOrder(Device device) {
        return switch (device.getType()) {
            case GATEWAY -> 0;
            case SWITCH -> 1;
            case ACCESS_POINT -> 2;
        };
    }

    @Override
    public GetDeviceInfoResponse getDeviceInfoByMacAddress(String macAddress) {

        var device = repository.findByMacAddress(macAddress)
                .orElseThrow(DeviceNotFoundException::new);

        return new GetDeviceInfoResponse(mapper.toDTO(device));
    }

    @Override
    public GetDeviceTopologyResponse getAllDevicesInTopology() {

        var allDevices = repository.findAll();

        Map<Long, List<Device>> childrenMap = allDevices.stream()
                .filter(d -> d.getUplink() != null)
                .collect(Collectors.groupingBy(d -> d.getUplink().getId()));

        List<Device> roots = allDevices.stream()
                .filter(d -> d.getUplink() == null)
                .toList();

        List<TopologyNode> topology = roots.stream()
                .map(d -> buildTree(d, childrenMap))
                .toList();

        return new GetDeviceTopologyResponse(topology);
    }

    @Override
    public GetDeviceTopologyResponse getDeviceTopologyFromRoot(String macAddress) {

        List<Device> allDevices = repository.findAll();

        Map<Long, List<Device>> childrenMap = allDevices.stream()
                .filter(d -> d.getUplink() != null)
                .collect(Collectors.groupingBy(d -> d.getUplink().getId()));

        Device root = allDevices.stream()
                .filter(d -> d.getMacAddress().equals(macAddress))
                .findFirst()
                .orElseThrow(DeviceNotFoundException::new);

        var topologyNode = buildTree(root, childrenMap);

        return new GetDeviceTopologyResponse(List.of(topologyNode));
    }

    private TopologyNode buildTree(Device device,
                                   Map<Long, List<Device>> childrenMap) {

        List<Device> children = childrenMap.getOrDefault(device.getId(), List.of());

        List<TopologyNode> childNodes = children.stream()
                .map(child -> buildTree(child, childrenMap))
                .toList();

        return new TopologyNode(device.getMacAddress(), childNodes);
    }
}
