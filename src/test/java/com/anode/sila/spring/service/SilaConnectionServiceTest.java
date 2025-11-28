package com.anode.sila.spring.service;

import com.anode.sila.context.ConnectionManager;
import com.anode.sila.spring.config.SilaProperties;
import com.anode.sila.spring.event.SilaServerConnectedEvent;
import com.anode.sila.spring.event.SilaServerStateChangedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SilaConnectionService.
 */
class SilaConnectionServiceTest {

    private ConnectionManager connectionManager;
    private SilaProperties properties;
    private ApplicationEventPublisher eventPublisher;
    private SilaConnectionService service;

    @BeforeEach
    void setUp() {
        connectionManager = ConnectionManager.getInstance();
        properties = new SilaProperties();
        eventPublisher = mock(ApplicationEventPublisher.class);
        service = new SilaConnectionService(connectionManager, properties, eventPublisher);
    }

    @Test
    void testServiceCreation() {
        assertThat(service).isNotNull();
        assertThat(service.getConnectionManager()).isSameAs(connectionManager);
    }

    @Test
    void testGetAllServersInitiallyEmpty() {
        assertThat(service.getAllServers()).isEmpty();
    }

    @Test
    void testGetServerReturnsNullForNonexistent() {
        assertThat(service.getServer(java.util.UUID.randomUUID())).isNull();
    }

    @Test
    void testEventsDisabled() {
        properties.setEnableEvents(false);
        SilaConnectionService serviceNoEvents = new SilaConnectionService(
                connectionManager, properties, eventPublisher);

        assertThat(serviceNoEvents).isNotNull();
        // Events should not be published when disabled
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void testServerNameTracking() {
        SilaProperties.ServerConfig serverConfig = new SilaProperties.ServerConfig();
        serverConfig.setHost("localhost");
        serverConfig.setPort(50051);
        serverConfig.setName("Test Server");

        // Note: This test doesn't actually connect, just tests the service structure
        assertThat(service.getServerName(java.util.UUID.randomUUID())).isNull();
    }

    @Test
    void testGetConnectionManager() {
        assertThat(service.getConnectionManager()).isNotNull();
        assertThat(service.getConnectionManager()).isSameAs(connectionManager);
    }
}
