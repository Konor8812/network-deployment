package com.illia.network.e2e;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.illia.network.model.dto.request.RegisterNewDeviceRequest;
import com.illia.network.model.enums.DeviceType;
import com.illia.network.repository.DeviceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DeviceE2ETest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DeviceRepository repository;

    @BeforeEach
    void cleanDb() {
        repository.deleteAll();
    }

    @Test
    void registerDevices_thenGetAll_shouldReturnSorted() throws Exception {

        var gateway = new RegisterNewDeviceRequest(
                DeviceType.GATEWAY, "GW", null
        );

        var switchDevice = new RegisterNewDeviceRequest(
                DeviceType.SWITCH, "SW", "GW"
        );

        var ap = new RegisterNewDeviceRequest(
                DeviceType.ACCESS_POINT, "AP", "SW"
        );

        mockMvc.perform(post("/v1/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(gateway)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/v1/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(switchDevice)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/v1/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ap)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/v1/devices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.devices.length()").value(3))
                .andExpect(jsonPath("$.devices[0].type").value("GATEWAY"))
                .andExpect(jsonPath("$.devices[1].type").value("SWITCH"))
                .andExpect(jsonPath("$.devices[2].type").value("ACCESS_POINT"));
    }

    @Test
    void registerHierarchy_thenGetTopology_shouldReturnFullTree() throws Exception {

        mockMvc.perform(post("/v1/devices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        new RegisterNewDeviceRequest(DeviceType.GATEWAY, "GW", null)
                )));

        mockMvc.perform(post("/v1/devices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        new RegisterNewDeviceRequest(DeviceType.SWITCH, "SW", "GW")
                )));

        mockMvc.perform(post("/v1/devices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        new RegisterNewDeviceRequest(DeviceType.ACCESS_POINT, "AP", "SW")
                )));

        mockMvc.perform(get("/v1/devices/topology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roots.length()").value(1))
                .andExpect(jsonPath("$.roots[0].macAddress").value("GW"))
                .andExpect(jsonPath("$.roots[0].children[0].macAddress").value("SW"))
                .andExpect(jsonPath("$.roots[0].children[0].children[0].macAddress").value("AP"));
    }

    @Test
    void registerHierarchy_thenGetSubtree_shouldReturnOnlyBranch() throws Exception {

        mockMvc.perform(post("/v1/devices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        new RegisterNewDeviceRequest(DeviceType.GATEWAY, "GW2", null)
                )));

        mockMvc.perform(post("/v1/devices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        new RegisterNewDeviceRequest(DeviceType.SWITCH, "SW2", "GW2")
                )));

        mockMvc.perform(post("/v1/devices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        new RegisterNewDeviceRequest(DeviceType.ACCESS_POINT, "AP2", "SW2")
                )));

        mockMvc.perform(get("/v1/devices/topology/SW2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roots.length()").value(1))
                .andExpect(jsonPath("$.roots[0].macAddress").value("SW2"))
                .andExpect(jsonPath("$.roots[0].children[0].macAddress").value("AP2"));
    }

    @Test
    void duplicateMac_shouldReturnBadRequest() throws Exception {

        var request = new RegisterNewDeviceRequest(
                DeviceType.GATEWAY, "DUP", null
        );

        mockMvc.perform(post("/v1/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/v1/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getUnknownDevice_shouldReturn404() throws Exception {

        mockMvc.perform(get("/v1/devices/UNKNOWN"))
                .andExpect(status().isNotFound());
    }

}