package com.illia.network.model.dto.response;

import com.illia.network.model.dto.TopologyNode;

import java.util.List;

public record GetDeviceTopologyResponse(List<TopologyNode> roots) {
}
