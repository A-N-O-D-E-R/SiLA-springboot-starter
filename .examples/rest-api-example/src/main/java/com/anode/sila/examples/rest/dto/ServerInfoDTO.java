package com.anode.sila.examples.rest.dto;

import java.util.UUID;

/**
 * Data Transfer Object for server information.
 */
public class ServerInfoDTO {

    private UUID uuid;
    private String name;
    private boolean online;
    private int featureCount;
    private int commandCount;
    private int propertyCount;

    public ServerInfoDTO() {
    }

    public ServerInfoDTO(UUID uuid, String name, boolean online,
                         int featureCount, int commandCount, int propertyCount) {
        this.uuid = uuid;
        this.name = name;
        this.online = online;
        this.featureCount = featureCount;
        this.commandCount = commandCount;
        this.propertyCount = propertyCount;
    }

    // Getters and Setters

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }

    public int getFeatureCount() {
        return featureCount;
    }

    public void setFeatureCount(int featureCount) {
        this.featureCount = featureCount;
    }

    public int getCommandCount() {
        return commandCount;
    }

    public void setCommandCount(int commandCount) {
        this.commandCount = commandCount;
    }

    public int getPropertyCount() {
        return propertyCount;
    }

    public void setPropertyCount(int propertyCount) {
        this.propertyCount = propertyCount;
    }
}
