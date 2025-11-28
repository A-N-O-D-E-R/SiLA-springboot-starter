package com.anode.sila.spring.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Configuration properties for SiLA servers.
 * <p>
 * Properties are prefixed with "sila" in application.properties or application.yml.
 * <p>
 * Example configuration:
 * <pre>
 * sila:
 *   auto-connect: true
 *   allow-unsecure-connection: false
 *   servers:
 *     - host: localhost
 *       port: 50051
 *       name: Test Server
 *       auto-connect: true
 *     - host: 192.168.1.100
 *       port: 50052
 *       certificate: |
 *         -----BEGIN CERTIFICATE-----
 *         ...
 *         -----END CERTIFICATE-----
 * </pre>
 */
@ConfigurationProperties(prefix = "sila")
public class SilaProperties {

    /**
     * Enable auto-connection to configured servers on startup.
     */
    private boolean autoConnect = true;

    /**
     * Allow unsecure connections (not recommended for production).
     * Only use for testing purposes.
     */
    private boolean allowUnsecureConnection = false;

    /**
     * List of SiLA servers to connect to.
     */
    private List<ServerConfig> servers = new ArrayList<>();

    /**
     * Enable Spring event publishing for connection state changes.
     */
    private boolean enableEvents = true;

    public boolean isAutoConnect() {
        return autoConnect;
    }

    public void setAutoConnect(boolean autoConnect) {
        this.autoConnect = autoConnect;
    }

    public boolean isAllowUnsecureConnection() {
        return allowUnsecureConnection;
    }

    public void setAllowUnsecureConnection(boolean allowUnsecureConnection) {
        this.allowUnsecureConnection = allowUnsecureConnection;
    }

    public List<ServerConfig> getServers() {
        return servers;
    }

    public void setServers(List<ServerConfig> servers) {
        this.servers = servers;
    }

    public boolean isEnableEvents() {
        return enableEvents;
    }

    public void setEnableEvents(boolean enableEvents) {
        this.enableEvents = enableEvents;
    }

    /**
     * Configuration for a single SiLA server.
     */
    public static class ServerConfig {

        /**
         * Server hostname or IP address.
         */
        private String host;

        /**
         * Server port.
         */
        private int port = 50051;

        /**
         * Optional server name for identification.
         */
        private String name;

        /**
         * Optional self-signed certificate for secure connection.
         */
        private String certificate;

        /**
         * Enable auto-connection for this specific server.
         * Defaults to the global auto-connect setting.
         */
        private Boolean autoConnect;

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

        public Boolean getAutoConnect() {
            return autoConnect;
        }

        public void setAutoConnect(Boolean autoConnect) {
            this.autoConnect = autoConnect;
        }

        /**
         * Determines if this server should auto-connect, considering both
         * server-specific and global settings.
         *
         * @param globalAutoConnect The global auto-connect setting.
         * @return true if should auto-connect, false otherwise.
         */
        public boolean shouldAutoConnect(boolean globalAutoConnect) {
            return autoConnect != null ? autoConnect : globalAutoConnect;
        }
    }
}
