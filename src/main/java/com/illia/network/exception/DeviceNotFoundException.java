package com.illia.network.exception;

public class DeviceNotFoundException extends RuntimeException {
    public DeviceNotFoundException() {
        super("Device not found");
    }
}
