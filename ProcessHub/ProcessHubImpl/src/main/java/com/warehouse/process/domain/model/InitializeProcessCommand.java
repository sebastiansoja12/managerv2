package com.warehouse.process.domain.model;

public class InitializeProcessCommand {
    private String request;
    private DeviceInformation deviceInformation;

    InitializeProcessCommand(final String request, final DeviceInformation deviceInformation) {
        this.request = request;
        this.deviceInformation = deviceInformation;
    }

    public String request() {
        return request;
    }

    public DeviceInformation deviceInformation() {
        return deviceInformation;
    }

    public static InitializeProcessCommandBuilder builder() {
        return new InitializeProcessCommandBuilder();
    }

    public static class InitializeProcessCommandBuilder {

        private String request;
        private DeviceInformation deviceInformation;

        InitializeProcessCommandBuilder() {
        }

        public InitializeProcessCommandBuilder request(final String request) {
            this.request = request;
            return this;
        }

        public InitializeProcessCommandBuilder deviceInformation(final DeviceInformation deviceInformation) {
            this.deviceInformation = deviceInformation;
            return this;
        }

        public InitializeProcessCommand build() {
            return new InitializeProcessCommand(request, deviceInformation);
        }
    }
}
