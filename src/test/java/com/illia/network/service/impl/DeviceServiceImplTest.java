package com.illia.network.service.impl;

import com.illia.network.exception.DeviceNotFoundException;
import com.illia.network.exception.DeviceRegistrationException;
import com.illia.network.mapper.DeviceMapper;
import com.illia.network.model.dto.DeviceDTO;
import com.illia.network.model.dto.TopologyNode;
import com.illia.network.model.dto.request.RegisterNewDeviceRequest;
import com.illia.network.model.entity.Device;
import com.illia.network.model.enums.DeviceType;
import com.illia.network.repository.DeviceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeviceServiceImplTest {

    @Mock
    private DeviceRepository repository;

    @Mock
    private DeviceMapper mapper;

    @InjectMocks
    private DeviceServiceImpl service;

    private static final String MAC = "AA:BB:CC";

    @Test
    void registerNewDevice_withoutUplink_success() {
        var request = new RegisterNewDeviceRequest(DeviceType.GATEWAY, MAC, null);

        when(repository.existsByMacAddress(MAC)).thenReturn(false);

        Device savedDevice = Device.builder()
                .id(1L)
                .type(DeviceType.GATEWAY)
                .macAddress(MAC)
                .uplink(null)
                .build();

        when(repository.save(any(Device.class))).thenReturn(savedDevice);
        when(mapper.toDTO(any(Device.class))).thenReturn(null); // adjust if needed

        var response = service.registerNewDevice(request);

        verify(repository).save(any(Device.class));
        assertThat(response).isNotNull();
    }

    @Test
    void registerNewDevice_withUplink_success() {
        var request = new RegisterNewDeviceRequest(DeviceType.SWITCH, MAC, "UPLINK");

        Device uplink = Device.builder()
                .id(10L)
                .macAddress("UPLINK")
                .type(DeviceType.GATEWAY)
                .build();

        when(repository.existsByMacAddress(MAC)).thenReturn(false);
        when(repository.findByMacAddress("UPLINK")).thenReturn(Optional.of(uplink));

        when(repository.save(any(Device.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(mapper.toDTO(any(Device.class))).thenReturn(null);

        service.registerNewDevice(request);

        ArgumentCaptor<Device> captor = ArgumentCaptor.forClass(Device.class);
        verify(repository).save(captor.capture());

        Device saved = captor.getValue();

        assertThat(saved.getUplink()).isEqualTo(uplink);
        assertThat(saved.getType()).isEqualTo(DeviceType.SWITCH);
    }


    @Test
    void registerNewDevice_macAlreadyExists_shouldThrow() {
        var request = new RegisterNewDeviceRequest(DeviceType.GATEWAY, MAC, null);

        when(repository.existsByMacAddress(MAC)).thenReturn(true);

        assertThatThrownBy(() -> service.registerNewDevice(request))
                .isInstanceOf(DeviceRegistrationException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void registerNewDevice_uplinkNotFound_shouldThrow() {
        var request = new RegisterNewDeviceRequest(DeviceType.SWITCH, MAC, "UPLINK");

        when(repository.existsByMacAddress(MAC)).thenReturn(false);
        when(repository.findByMacAddress("UPLINK")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.registerNewDevice(request))
                .isInstanceOf(DeviceRegistrationException.class);

        verify(repository, never()).save(any());
    }


    @Test
    void registerNewDevice_selfReference_shouldThrow() {
        var request = new RegisterNewDeviceRequest(DeviceType.GATEWAY, MAC, MAC);

        when(repository.existsByMacAddress(MAC)).thenReturn(false);

        assertThatThrownBy(() -> service.registerNewDevice(request))
                .isInstanceOf(DeviceRegistrationException.class);

        verify(repository, never()).save(any());
    }


    @Test
    void getAllDevices_shouldSortByDeviceTypeOrder() {
        Device accessPoint = Device.builder().id(3L).type(DeviceType.ACCESS_POINT).macAddress("AP").build();
        Device gateway = Device.builder().id(1L).type(DeviceType.GATEWAY).macAddress("GW").build();
        Device sw = Device.builder().id(2L).type(DeviceType.SWITCH).macAddress("SW").build();

        when(repository.findAll()).thenReturn(List.of(accessPoint, gateway, sw));

        when(mapper.toDTO(any(Device.class)))
                .thenAnswer(invocation -> {
                    var device = (Device) invocation.getArgument(0);
                    return new DeviceDTO(device.getId(), device.getType(), device.getMacAddress(), null);
                });

        var response = service.getAllDevices();

        List<?> devices = response.devices();

        assertThat(devices).hasSize(3);
        assertThat(((DeviceDTO) devices.get(0)).type()).isEqualTo(DeviceType.GATEWAY);
        assertThat(((DeviceDTO) devices.get(1)).type()).isEqualTo(DeviceType.SWITCH);
        assertThat(((DeviceDTO) devices.get(2)).type()).isEqualTo(DeviceType.ACCESS_POINT);
    }

    @Test
    void getAllDevices_empty_shouldReturnEmptyList() {
        when(repository.findAll()).thenReturn(List.of());

        var response = service.getAllDevices();

        assertThat(response.devices()).isEmpty();
    }

    @Test
    void getDeviceInfo_existingMac_shouldReturnDevice() {
        Device device = Device.builder()
                .id(1L)
                .type(DeviceType.GATEWAY)
                .macAddress(MAC)
                .build();

        when(repository.findByMacAddress(MAC)).thenReturn(Optional.of(device));
        when(mapper.toDTO(device)).thenReturn(null);

        var response = service.getDeviceInfoByMacAddress(MAC);

        assertThat(response).isNotNull();
    }

    @Test
    void getDeviceInfo_notFound_shouldThrow() {
        when(repository.findByMacAddress(MAC)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getDeviceInfoByMacAddress(MAC))
                .isInstanceOf(DeviceNotFoundException.class);
    }

    @Test
    void getAllDevicesInTopology_singleRoot() {
        Device root = Device.builder()
                .id(1L)
                .macAddress("GW")
                .type(DeviceType.GATEWAY)
                .build();

        when(repository.findAll()).thenReturn(List.of(root));

        var response = service.getAllDevicesInTopology();

        assertThat(response.roots()).hasSize(1);
        assertThat(response.roots().getFirst().macAddress()).isEqualTo("GW");
    }

    @Test
    void getAllDevicesInTopology_multiLevelHierarchy() {
        Device gateway = Device.builder().id(1L).macAddress("GW").type(DeviceType.GATEWAY).build();
        Device sw = Device.builder().id(2L).macAddress("SW").type(DeviceType.SWITCH).uplink(gateway).build();
        Device ap = Device.builder().id(3L).macAddress("AP").type(DeviceType.ACCESS_POINT).uplink(sw).build();

        when(repository.findAll()).thenReturn(List.of(gateway, sw, ap));

        var response = service.getAllDevicesInTopology();

        List<TopologyNode> topology = response.roots();

        assertThat(topology).hasSize(1);

        TopologyNode root = topology.getFirst();
        assertThat(root.children()).hasSize(1);
        assertThat(root.children().getFirst().children()).hasSize(1);
    }

    @Test
    void getAllDevicesInTopology_multipleRoots() {
        Device root1 = Device.builder().id(1L).macAddress("GW1").build();
        Device root2 = Device.builder().id(2L).macAddress("GW2").build();

        when(repository.findAll()).thenReturn(List.of(root1, root2));

        var response = service.getAllDevicesInTopology();

        assertThat(response.roots()).hasSize(2);
    }

    @Test
    void getAllDevicesInTopology_empty() {
        when(repository.findAll()).thenReturn(List.of());

        var response = service.getAllDevicesInTopology();

        assertThat(response.roots()).isEmpty();
    }

    @Test
    void getDeviceTopologyFromRoot_shouldReturnSubtree() {
        Device gateway = Device.builder().id(1L).macAddress("GW").build();
        Device sw = Device.builder().id(2L).macAddress("SW").uplink(gateway).build();

        when(repository.findAll()).thenReturn(List.of(gateway, sw));

        var response = service.getDeviceTopologyFromRoot("GW");

        assertThat(response.roots()).hasSize(1);
        assertThat(response.roots().getFirst().children()).hasSize(1);
    }

    @Test
    void getDeviceTopologyFromRoot_notFound_shouldThrow() {
        when(repository.findAll()).thenReturn(List.of());

        assertThatThrownBy(() -> service.getDeviceTopologyFromRoot("UNKNOWN"))
                .isInstanceOf(DeviceNotFoundException.class);
    }

}