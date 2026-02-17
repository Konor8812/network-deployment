package com.illia.network.model.dto;

import java.util.List;

public record TopologyNode(
        String macAddress,
        List<TopologyNode> children
) {
}
