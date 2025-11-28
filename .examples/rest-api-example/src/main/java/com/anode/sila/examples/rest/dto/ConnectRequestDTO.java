package com.anode.sila.examples.rest.dto;

/**
 * Data Transfer Object for server connection requests.
 */
public class ConnectRequestDTO {

    private String host;
    private int port = 50051;
    private String name;
    private String certificate;

    public ConnectRequestDTO() {
    }

    public ConnectRequestDTO(String host, int port) {
        this.host = host;
        this.port = port;
    }

    // Getters and Setters

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCertificate() {
        return certificate;
    }

    public void setCertificate(String certificate) {
        this.certificate = certificate;
    }
}
