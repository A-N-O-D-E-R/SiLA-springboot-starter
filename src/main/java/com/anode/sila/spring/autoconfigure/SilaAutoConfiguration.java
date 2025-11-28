package com.anode.sila.spring.autoconfigure;

import com.anode.sila.context.ConnectionManager;
import com.anode.sila.spring.config.SilaProperties;
import com.anode.sila.spring.service.SilaConnectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;

import java.util.UUID;

/**
 * Auto-configuration for SiLA Command API integration with Spring Boot.
 * <p>
 * This configuration is automatically applied when the SiLA Command API is on the classpath.
 * It provides:
 * <ul>
 *   <li>Automatic ConnectionManager initialization</li>
 *   <li>SilaConnectionService as a Spring bean</li>
 *   <li>Configuration from application.properties/yml</li>
 *   <li>Auto-connection to configured servers on startup</li>
 *   <li>Spring event publishing for connection state changes</li>
 * </ul>
 * <p>
 * To disable auto-configuration, add to application.properties:
 * <pre>
 * spring.autoconfigure.exclude=com.anode.sila.spring.autoconfigure.SilaAutoConfiguration
 * </pre>
 */
@AutoConfiguration
@ConditionalOnClass(ConnectionManager.class)
@EnableConfigurationProperties(SilaProperties.class)
public class SilaAutoConfiguration {

    private static final Logger log = LoggerFactory.getLogger(SilaAutoConfiguration.class);

    /**
     * Creates the ConnectionManager bean.
     * <p>
     * This bean is a singleton that manages all SiLA server connections.
     *
     * @param properties The SiLA configuration properties.
     * @return The ConnectionManager instance.
     */
    @Bean
    @ConditionalOnMissingBean
    public ConnectionManager silaConnectionManager(SilaProperties properties) {
        log.info("Initializing SiLA ConnectionManager");
        ConnectionManager manager = ConnectionManager.getInstance();

        // Configure unsecure connection setting
        if (properties.isAllowUnsecureConnection()) {
            log.warn("Allowing unsecure SiLA connections - NOT RECOMMENDED FOR PRODUCTION!");
            manager.setAllowUnsecureConnection(true);
        }

        return manager;
    }

    /**
     * Creates the SilaConnectionService bean.
     * <p>
     * This service provides a Spring-friendly API for managing SiLA connections.
     *
     * @param connectionManager The ConnectionManager.
     * @param properties        The SiLA configuration properties.
     * @param eventPublisher    The Spring ApplicationEventPublisher.
     * @return The SilaConnectionService instance.
     */
    @Bean
    @ConditionalOnMissingBean
    public SilaConnectionService silaConnectionService(
            ConnectionManager connectionManager,
            SilaProperties properties,
            ApplicationEventPublisher eventPublisher) {
        log.info("Initializing SilaConnectionService");
        return new SilaConnectionService(connectionManager, properties, eventPublisher);
    }

    /**
     * Creates the SilaConnectionInitializer bean.
     * <p>
     * This initializer connects to configured servers on startup.
     *
     * @param connectionService The SilaConnectionService.
     * @param properties        The SiLA configuration properties.
     * @return The SilaConnectionInitializer instance.
     */
    @Bean
    @ConditionalOnMissingBean
    public SilaConnectionInitializer silaConnectionInitializer(
            SilaConnectionService connectionService,
            SilaProperties properties) {
        return new SilaConnectionInitializer(connectionService, properties);
    }

    /**
     * Initializer that connects to configured servers on application startup.
     */
    public static class SilaConnectionInitializer {

        private static final Logger log = LoggerFactory.getLogger(SilaConnectionInitializer.class);

        private final SilaConnectionService connectionService;
        private final SilaProperties properties;

        public SilaConnectionInitializer(
                SilaConnectionService connectionService,
                SilaProperties properties) {
            this.connectionService = connectionService;
            this.properties = properties;

            // Auto-connect to configured servers
            if (properties.isAutoConnect() && !properties.getServers().isEmpty()) {
                connectToConfiguredServers();
            }
        }

        private void connectToConfiguredServers() {
            log.info("Auto-connecting to {} configured SiLA server(s)", properties.getServers().size());

            for (SilaProperties.ServerConfig serverConfig : properties.getServers()) {
                if (serverConfig.shouldAutoConnect(properties.isAutoConnect())) {
                    connectToServer(serverConfig);
                }
            }
        }

        private void connectToServer(SilaProperties.ServerConfig serverConfig) {
            try {
                UUID serverUuid = connectionService.connect(serverConfig);
                String serverName = serverConfig.getName() != null ?
                        serverConfig.getName() : serverConfig.getHost();
                log.info("Connected to SiLA server '{}' (UUID: {})", serverName, serverUuid);
            } catch (Exception e) {
                String serverName = serverConfig.getName() != null ?
                        serverConfig.getName() : serverConfig.getHost() + ":" + serverConfig.getPort();
                log.error("Failed to connect to SiLA server '{}': {}", serverName, e.getMessage());
            }
        }
    }
}
