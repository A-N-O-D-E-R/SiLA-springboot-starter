package com.anode.sila.examples.basic;

import com.anode.sila.context.CommandContext;
import com.anode.sila.context.FeatureContext;
import com.anode.sila.context.ServerContext;
import com.anode.sila.spring.service.SilaConnectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

/**
 * Example service that demonstrates SilaConnectionService usage.
 * <p>
 * This service implements CommandLineRunner to display server information
 * after the application has started and auto-connection is complete.
 */
@Service
public class SilaInfoService implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SilaInfoService.class);

    private final SilaConnectionService silaService;

    public SilaInfoService(SilaConnectionService silaService) {
        this.silaService = silaService;
    }

    @Override
    public void run(String... args) throws Exception {
        // Wait a moment for auto-connection to complete
        Thread.sleep(2000);

        displayServerSummary();
    }

    /**
     * Displays a summary of all connected servers.
     */
    public void displayServerSummary() {
        log.info("\n" + "=".repeat(80));
        log.info("SiLA Server Summary");
        log.info("=".repeat(80));

        if (silaService.getAllServers().isEmpty()) {
            log.info("No servers connected.");
            log.info("\nTo connect to a server, configure it in application.yml:");
            log.info("  sila:");
            log.info("    servers:");
            log.info("      - host: localhost");
            log.info("        port: 50051");
        } else {
            log.info("Total Servers: {}", silaService.getAllServers().size());

            for (ServerContext server : silaService.getAllServers()) {
                displayServerDetails(server);
            }
        }

        log.info("=".repeat(80) + "\n");
    }

    /**
     * Displays detailed information about a specific server.
     *
     * @param server The server context.
     */
    private void displayServerDetails(ServerContext server) {
        String serverName = silaService.getServerName(server.getServerUuid());

        log.info("\nServer: {}", serverName != null ? serverName : server.getServerUuid());
        log.info("  UUID: {}", server.getServerUuid());
        log.info("  Status: {}", server.isOnline() ? "ONLINE" : "OFFLINE");
        log.info("  Features: {}", server.getFeatureCtxList().size());

        // Count total commands and properties
        int totalCommands = 0;
        int totalProperties = 0;

        for (FeatureContext feature : server.getFeatureCtxList()) {
            totalCommands += feature.getCommandCtxList().size();
            totalProperties += feature.getPropertyCtxList().size();
        }

        log.info("  Total Commands: {}", totalCommands);
        log.info("  Total Properties: {}", totalProperties);

        // Display feature breakdown
        if (!server.getFeatureCtxList().isEmpty()) {
            log.info("\n  Feature Breakdown:");
            for (FeatureContext feature : server.getFeatureCtxSortedList()) {
                log.info("    {} [{}] - {} commands, {} properties",
                        feature.isCoreFeature() ? "CORE" : "FEAT",
                        feature.getDisplayName(),
                        feature.getCommandCtxList().size(),
                        feature.getPropertyCtxList().size());
            }
        }
    }

    /**
     * Finds and displays a specific command.
     *
     * @param serverUuid The server UUID.
     * @param featureFqi The fully qualified feature identifier.
     * @param commandId  The command identifier.
     */
    public void displayCommand(java.util.UUID serverUuid, String featureFqi, String commandId) {
        CommandContext cmd = silaService.getCommand(serverUuid, featureFqi, commandId);

        if (cmd == null) {
            log.warn("Command not found: {}/{}", featureFqi, commandId);
            return;
        }

        log.info("\nCommand Details:");
        log.info("  Name: {}", cmd.getDisplayName());
        log.info("  Identifier: {}", cmd.getCommand().getIdentifier());
        log.info("  FQI: {}", cmd.getFullyQualifiedIdentifier());
        log.info("  Observable: {}", cmd.getCommand().getObservable());
        log.info("  Description: {}", cmd.getCommand().getDescription());

        // Display parameters
        if (!cmd.getCommand().getParameter().isEmpty()) {
            log.info("  Parameters:");
            cmd.getCommand().getParameter().forEach(param ->
                    log.info("    - {} ({}): {}",
                            param.getDisplayName(),
                            param.getIdentifier(),
                            param.getDataType().getBasic())
            );
        }

        // Display responses
        if (!cmd.getCommand().getResponse().isEmpty()) {
            log.info("  Responses:");
            cmd.getCommand().getResponse().forEach(response ->
                    log.info("    - {} ({}): {}",
                            response.getDisplayName(),
                            response.getIdentifier(),
                            response.getDataType().getBasic())
            );
        }
    }
}
