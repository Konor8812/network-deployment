package com.illia.network.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.illia.network.exception.DeviceNotFoundException;
import com.illia.network.exception.DeviceRegistrationException;
import com.illia.network.model.dto.DeviceDTO;
import com.illia.network.model.dto.TopologyNode;
import com.illia.network.model.dto.request.RegisterNewDeviceRequest;
import com.illia.network.model.dto.response.GetDeviceInfoResponse;
import com.illia.network.model.dto.response.GetDeviceTopologyResponse;
import com.illia.network.model.dto.response.GetDevicesResponse;
import com.illia.network.model.dto.response.RegisterNewDeviceResponse;
import com.illia.network.model.enums.DeviceType;
import com.illia.network.service.DeviceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DeviceController.class)
class DeviceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private DeviceService service;

    @Test
    void registerNewDevice_success() throws Exception {

        var request = new RegisterNewDeviceRequest(
                DeviceType.GATEWAY,
                "AA:BB:CC",
                null
        );

        var dto = new DeviceDTO(1L, DeviceType.GATEWAY, "AA:BB:CC", null);

        var response = new RegisterNewDeviceResponse(dto);

        when(service.registerNewDevice(request)).thenReturn(response);

        mockMvc.perform(post("/v1/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.device.id").value(1))
                .andExpect(jsonPath("$.device.type").value("GATEWAY"))
                .andExpect(jsonPath("$.device.macAddress").value("AA:BB:CC"))
                .andExpect(jsonPath("$.device.uplinkMacAddress").doesNotExist());
    }

    @Test
    void registerNewDevice_duplicateMac_shouldReturnBadRequest() throws Exception {

        var request = new RegisterNewDeviceRequest(
                DeviceType.GATEWAY,
                "AA:BB:CC",
                null
        );

        when(service.registerNewDevice(request))
                .thenThrow(new DeviceRegistrationException("Device exists"));

        mockMvc.perform(post("/v1/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registerNewDevice_invalidPayload_shouldReturnBadRequest() throws Exception {

        String invalidJson = """
                {
                  "macAddress": "AA:BB:CC"
                }
                """;

        mockMvc.perform(post("/v1/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllDevices_success() throws Exception {

        var devices = List.of(
                new DeviceDTO(1L, DeviceType.GATEWAY, "GW", null),
                new DeviceDTO(2L, DeviceType.SWITCH, "SW", "GW"),
                new DeviceDTO(3L, DeviceType.ACCESS_POINT, "AP", "SW")
        );

        when(service.getAllDevices())
                .thenReturn(new GetDevicesResponse(devices));

        mockMvc.perform(get("/v1/devices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.devices.length()").value(3))
                .andExpect(jsonPath("$.devices[0].type").value("GATEWAY"))
                .andExpect(jsonPath("$.devices[1].type").value("SWITCH"))
                .andExpect(jsonPath("$.devices[2].type").value("ACCESS_POINT"));
    }

    @Test
    void getAllDevices_empty() throws Exception {

        when(service.getAllDevices())
                .thenReturn(new GetDevicesResponse(List.of()));

        mockMvc.perform(get("/v1/devices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.devices").isEmpty());
    }

    @Test
    void getDeviceInfo_success() throws Exception {

        var dto = new DeviceDTO(1L, DeviceType.GATEWAY, "GW", null);

        when(service.getDeviceInfoByMacAddress("GW"))
                .thenReturn(new GetDeviceInfoResponse(dto));

        mockMvc.perform(get("/v1/devices/GW"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.device.macAddress").value("GW"));
    }

    @Test
    void getDeviceInfo_notFound_shouldReturn404() throws Exception {

        when(service.getDeviceInfoByMacAddress("UNKNOWN"))
                .thenThrow(new DeviceNotFoundException());

        mockMvc.perform(get("/v1/devices/UNKNOWN"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllDevicesInTopology_success() throws Exception {

        var topology = List.of(
                new TopologyNode("GW",
                        List.of(
                                new TopologyNode("SW",
                                        List.of(
                                                new TopologyNode("AP", List.of())
                                        )
                                )
                        )
                )
        );

        when(service.getAllDevicesInTopology())
                .thenReturn(new GetDeviceTopologyResponse(topology));

        mockMvc.perform(get("/v1/devices/topology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roots[0].macAddress").value("GW"))
                .andExpect(jsonPath("$.roots[0].children[0].macAddress").value("SW"))
                .andExpect(jsonPath("$.roots[0].children[0].children[0].macAddress").value("AP"));
    }

    @Test
    void getAllDevicesInTopology_empty() throws Exception {

        when(service.getAllDevicesInTopology())
                .thenReturn(new GetDeviceTopologyResponse(List.of()));

        mockMvc.perform(get("/v1/devices/topology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roots").isEmpty());
    }

    @Test
    void getDeviceTopologyFromRoot_success() throws Exception {

        var subtree = List.of(
                new TopologyNode("SW",
                        List.of(new TopologyNode("AP", List.of()))
                )
        );

        when(service.getDeviceTopologyFromRoot("SW"))
                .thenReturn(new GetDeviceTopologyResponse(subtree));

        mockMvc.perform(get("/v1/devices/topology/SW"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roots[0].macAddress").value("SW"))
                .andExpect(jsonPath("$.roots[0].children[0].macAddress").value("AP"));
    }

    @Test
    void getDeviceTopologyFromRoot_notFound() throws Exception {

        when(service.getDeviceTopologyFromRoot("UNKNOWN"))
                .thenThrow(new DeviceNotFoundException());

        mockMvc.perform(get("/v1/devices/topology/UNKNOWN"))
                .andExpect(status().isNotFound());
    }

}