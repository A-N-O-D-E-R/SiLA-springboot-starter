package com.anode.sila.examples.basic;

import com.anode.sila.context.CommandContext;
import com.anode.sila.context.FeatureContext;
import com.anode.sila.context.PropertyContext;
import com.anode.sila.context.ServerContext;
import com.anode.sila.spring.event.SilaServerConnectedEvent;
import com.anode.sila.spring.event.SilaServerStateChangedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Example event handler that listens to SiLA server connection events.
 * <p>
 * This component demonstrates how to use Spring's @EventListener annotation
 * to react to SiLA connection state changes.
 */
@Component
public class SilaEventHandler {

    private static final Logger log = LoggerFactory.getLogger(SilaEventHandler.class);

    /**
     * Handles server connection events.
     * <p>
     * This method is called when a new SiLA server connection is established.
     * It logs the server UUID and displays available features, commands, and properties.
     *
     * @param event The server connected event.
     */
    @EventListener
    public void onServerConnected(SilaServerConnectedEvent event) {
        ServerContext server = event.getServerContext();

        log.info("=".repeat(80));
        log.info("SiLA Server Connected!");
        log.info("Server UUID: {}", server.getServerUuid());
        log.info("Server Online: {}", server.isOnline());
        log.info("Server-Initiated Connection: {}", server.isConnectionServerInitiated());
        log.info("=".repeat(80));

        // Display all features
        log.info("\nAvailable Features ({}):", server.getFeatureCtxList().size());
        for (FeatureContext feature : server.getFeatureCtxSortedList()) {
            log.info("  [{}] {} - {}",
                    feature.isCoreFeature() ? "CORE" : "FEAT",
                    feature.getDisplayName(),
                    feature.getFullyQualifiedIdentifier());

            // Display commands
            if (!feature.getCommandCtxList().isEmpty()) {
                log.info("    Commands ({}):", feature.getCommandCtxList().size());
                for (CommandContext cmd : feature.getCommandCtxSortedList()) {
                    log.info("      - {} ({})",
                            cmd.getDisplayName(),
                            cmd.getCommand().getIdentifier());
                }
            }

            // Display properties
            if (!feature.getPropertyCtxList().isEmpty()) {
                log.info("    Properties ({}):", feature.getPropertyCtxList().size());
                for (PropertyContext prop : feature.getPropertyCtxSortedList()) {
                    log.info("      - {} ({})",
                            prop.getDisplayName(),
                            prop.getProperty().getIdentifier());
                }
            }
        }

        log.info("\n" + "=".repeat(80));
    }

    /**
     * Handles server state change events.
     * <p>
     * This method is called when a server's connection state changes
     * (e.g., goes online or offline).
     *
     * @param event The server state changed event.
     */
    @EventListener
    public void onServerStateChanged(SilaServerStateChangedEvent event) {
        ServerContext server = event.getServerContext();

        String status = server.isOnline() ? "ONLINE" : "OFFLINE";
        log.info("Server {} is now {}", server.getServerUuid(), status);
    }
}
