package com.anode.sila.spring.service;

import com.anode.sila.context.CommandContext;
import com.anode.sila.context.ConnectionManager;
import com.anode.sila.context.FeatureContext;
import com.anode.sila.context.ServerContext;
import com.anode.sila.listener.ConnectionListener;
import com.anode.sila.spring.config.SilaProperties;
import com.anode.sila.spring.event.SilaServerConnectedEvent;
import com.anode.sila.spring.event.SilaServerStateChangedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;

import java.util.*;

/**
 * Spring service for managing SiLA server connections.
 * <p>
 * This service provides a Spring-friendly API on top of the ConnectionManager,
 * with automatic configuration from application properties and Spring event publishing.
 */
public class SilaConnectionService {

    private static final Logger log = LoggerFactory.getLogger(SilaConnectionService.class);

    private final ConnectionManager connectionManager;
    private final SilaProperties properties;
    private final ApplicationEventPublisher eventPublisher;
    private final Map<UUID, String> serverNames = new HashMap<>();

    public SilaConnectionService(
            ConnectionManager connectionManager,
            SilaProperties properties,
            ApplicationEventPublisher eventPublisher) {
        this.connectionManager = connectionManager;
        this.properties = properties;
        this.eventPublisher = eventPublisher;

        // Register connection listener if events are enabled
        if (properties.isEnableEvents()) {
            connectionManager.addConnectionListener(new SpringConnectionListener());
        }
    }

    /**
     * Connects to a SiLA server.
     *
     * @param host The server hostname or IP address.
     * @param port The server port.
     * @return The UUID of the connected server.
     * @throws Exception If connection fails.
     */
    public UUID connect(String host, int port) throws Exception {
        log.info("Connecting to SiLA server at {}:{}", host, port);
        return connectionManager.addServer(host, port);
    }

    /**
     * Connects to a SiLA server with a self-signed certificate.
     *
     * @param host        The server hostname or IP address.
     * @param port        The server port.
     * @param certificate The self-signed certificate.
     * @return The UUID of the connected server.
     * @throws Exception If connection fails.
     */
    public UUID connect(String host, int port, String certificate) throws Exception {
        log.info("Connecting to SiLA server at {}:{} with certificate", host, port);
        return connectionManager.addServer(host, port, certificate);
    }

    /**
     * Connects to a SiLA server using server configuration.
     *
     * @param serverConfig The server configuration.
     * @return The UUID of the connected server.
     * @throws Exception If connection fails.
     */
    public UUID connect(SilaProperties.ServerConfig serverConfig) throws Exception {
        UUID uuid;
        if (serverConfig.getCertificate() != null && !serverConfig.getCertificate().isBlank()) {
            uuid = connect(serverConfig.getHost(), serverConfig.getPort(), serverConfig.getCertificate());
        } else {
            uuid = connect(serverConfig.getHost(), serverConfig.getPort());
        }

        // Store server name if provided
        if (serverConfig.getName() != null && !serverConfig.getName().isBlank()) {
            serverNames.put(uuid, serverConfig.getName());
        }

        return uuid;
    }

    /**
     * Disconnects from a SiLA server.
     *
     * @param serverUuid The UUID of the server to disconnect.
     */
    public void disconnect(UUID serverUuid) {
        log.info("Disconnecting from SiLA server {}", serverUuid);
        connectionManager.removeServer(serverUuid);
        serverNames.remove(serverUuid);
    }

    /**
     * Gets a server context by UUID.
     *
     * @param serverUuid The server UUID.
     * @return The ServerContext, or null if not found.
     */
    public ServerContext getServer(UUID serverUuid) {
        return connectionManager.getServerCtx(serverUuid);
    }

    /**
     * Gets all connected server contexts.
     *
     * @return A collection of all ServerContext objects.
     */
    public Collection<ServerContext> getAllServers() {
        return connectionManager.getServerCtxList();
    }

    /**
     * Gets a feature context from a server.
     *
     * @param serverUuid                     The server UUID.
     * @param fullyQualifiedFeatureIdentifier The fully qualified feature identifier.
     * @return The FeatureContext, or null if not found.
     */
    public FeatureContext getFeature(UUID serverUuid, String fullyQualifiedFeatureIdentifier) {
        ServerContext serverCtx = getServer(serverUuid);
        return serverCtx != null ? serverCtx.getFeatureCtx(fullyQualifiedFeatureIdentifier) : null;
    }

    /**
     * Gets a command context from a server feature.
     *
     * @param serverUuid                     The server UUID.
     * @param fullyQualifiedFeatureIdentifier The fully qualified feature identifier.
     * @param commandIdentifier               The command identifier.
     * @return The CommandContext, or null if not found.
     */
    public CommandContext getCommand(UUID serverUuid, String fullyQualifiedFeatureIdentifier,
                                      String commandIdentifier) {
        FeatureContext featureCtx = getFeature(serverUuid, fullyQualifiedFeatureIdentifier);
        return featureCtx != null ? featureCtx.getCommandCtx(commandIdentifier) : null;
    }

    /**
     * Initiates a network scan to discover SiLA servers.
     */
    public void scanNetwork() {
        log.info("Scanning network for SiLA servers");
        connectionManager.scanNetwork();
    }

    /**
     * Gets the underlying ConnectionManager for advanced operations.
     *
     * @return The ConnectionManager instance.
     */
    public ConnectionManager getConnectionManager() {
        return connectionManager;
    }

    /**
     * Gets the server name if configured.
     *
     * @param serverUuid The server UUID.
     * @return The server name, or null if not configured.
     */
    public String getServerName(UUID serverUuid) {
        return serverNames.get(serverUuid);
    }

    /**
     * Internal connection listener that publishes Spring events.
     */
    private class SpringConnectionListener implements ConnectionListener {

        @Override
        public void onServerConnectionAdded(ServerContext serverCtx) {
            log.debug("Server connected: {}", serverCtx.getServerUuid());
            if (eventPublisher != null) {
                eventPublisher.publishEvent(
                        new SilaServerConnectedEvent(SilaConnectionService.this, serverCtx));
            }
        }

        @Override
        public void onServerConnectionChanged(ServerContext serverCtx) {
            log.debug("Server state changed: {} (online: {})",
                    serverCtx.getServerUuid(), serverCtx.isOnline());
            if (eventPublisher != null) {
                eventPublisher.publishEvent(
                        new SilaServerStateChangedEvent(SilaConnectionService.this, serverCtx));
            }
        }
    }
}
