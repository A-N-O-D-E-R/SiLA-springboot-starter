package com.anode.sila.examples.rest.controller;

import com.anode.sila.context.CommandContext;
import com.anode.sila.context.FeatureContext;
import com.anode.sila.context.ServerContext;
import com.anode.sila.examples.rest.dto.ConnectRequestDTO;
import com.anode.sila.examples.rest.dto.ServerInfoDTO;
import com.anode.sila.spring.service.SilaConnectionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * REST controller for managing SiLA server connections.
 */
@RestController
@RequestMapping("/api/servers")
public class SilaServerController {

    private final SilaConnectionService silaService;

    public SilaServerController(SilaConnectionService silaService) {
        this.silaService = silaService;
    }

    /**
     * Lists all connected servers.
     *
     * @return List of server information DTOs.
     */
    @GetMapping
    public ResponseEntity<List<ServerInfoDTO>> getAllServers() {
        List<ServerInfoDTO> servers = silaService.getAllServers().stream()
                .map(this::toServerInfoDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(servers);
    }

    /**
     * Gets information about a specific server.
     *
     * @param uuid The server UUID.
     * @return Server information DTO.
     */
    @GetMapping("/{uuid}")
    public ResponseEntity<ServerInfoDTO> getServer(@PathVariable UUID uuid) {
        ServerContext server = silaService.getServer(uuid);

        if (server == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(toServerInfoDTO(server));
    }

    /**
     * Connects to a new SiLA server.
     *
     * @param request The connection request.
     * @return The UUID of the connected server.
     */
    @PostMapping
    public ResponseEntity<Map<String, String>> connectServer(@RequestBody ConnectRequestDTO request) {
        try {
            UUID uuid;
            if (request.getCertificate() != null && !request.getCertificate().isBlank()) {
                uuid = silaService.connect(request.getHost(), request.getPort(), request.getCertificate());
            } else {
                uuid = silaService.connect(request.getHost(), request.getPort());
            }

            Map<String, String> response = new HashMap<>();
            response.put("uuid", uuid.toString());
            response.put("message", "Connected successfully");

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    /**
     * Disconnects from a server.
     *
     * @param uuid The server UUID.
     * @return Success message.
     */
    @DeleteMapping("/{uuid}")
    public ResponseEntity<Map<String, String>> disconnectServer(@PathVariable UUID uuid) {
        ServerContext server = silaService.getServer(uuid);

        if (server == null) {
            return ResponseEntity.notFound().build();
        }

        silaService.disconnect(uuid);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Disconnected successfully");
        return ResponseEntity.ok(response);
    }

    /**
     * Gets all features for a server.
     *
     * @param uuid The server UUID.
     * @return List of feature information.
     */
    @GetMapping("/{uuid}/features")
    public ResponseEntity<List<Map<String, Object>>> getFeatures(@PathVariable UUID uuid) {
        ServerContext server = silaService.getServer(uuid);

        if (server == null) {
            return ResponseEntity.notFound().build();
        }

        List<Map<String, Object>> features = server.getFeatureCtxList().stream()
                .map(this::toFeatureMap)
                .collect(Collectors.toList());

        return ResponseEntity.ok(features);
    }

    /**
     * Gets all commands for a specific feature.
     *
     * @param uuid       The server UUID.
     * @param featureFqi The fully qualified feature identifier.
     * @return List of command information.
     */
    @GetMapping("/{uuid}/features/{featureFqi}/commands")
    public ResponseEntity<List<Map<String, Object>>> getCommands(
            @PathVariable UUID uuid,
            @PathVariable String featureFqi) {

        FeatureContext feature = silaService.getFeature(uuid, featureFqi);

        if (feature == null) {
            return ResponseEntity.notFound().build();
        }

        List<Map<String, Object>> commands = feature.getCommandCtxList().stream()
                .map(this::toCommandMap)
                .collect(Collectors.toList());

        return ResponseEntity.ok(commands);
    }

    /**
     * Initiates a network scan for SiLA servers.
     *
     * @return Success message.
     */
    @PostMapping("/scan")
    public ResponseEntity<Map<String, String>> scanNetwork() {
        silaService.scanNetwork();

        Map<String, String> response = new HashMap<>();
        response.put("message", "Network scan initiated");
        return ResponseEntity.ok(response);
    }

    // Helper methods

    private ServerInfoDTO toServerInfoDTO(ServerContext server) {
        int commandCount = 0;
        int propertyCount = 0;

        for (FeatureContext feature : server.getFeatureCtxList()) {
            commandCount += feature.getCommandCtxList().size();
            propertyCount += feature.getPropertyCtxList().size();
        }

        String name = silaService.getServerName(server.getServerUuid());

        return new ServerInfoDTO(
                server.getServerUuid(),
                name != null ? name : server.getServerUuid().toString(),
                server.isOnline(),
                server.getFeatureCtxList().size(),
                commandCount,
                propertyCount
        );
    }

    private Map<String, Object> toFeatureMap(FeatureContext feature) {
        Map<String, Object> map = new HashMap<>();
        map.put("fqi", feature.getFullyQualifiedIdentifier());
        map.put("identifier", feature.getFeatureId());
        map.put("displayName", feature.getDisplayName());
        map.put("isCoreFeature", feature.isCoreFeature());
        map.put("commandCount", feature.getCommandCtxList().size());
        map.put("propertyCount", feature.getPropertyCtxList().size());
        return map;
    }

    private Map<String, Object> toCommandMap(CommandContext cmd) {
        Map<String, Object> map = new HashMap<>();
        map.put("fqi", cmd.getFullyQualifiedIdentifier());
        map.put("identifier", cmd.getCommand().getIdentifier());
        map.put("displayName", cmd.getDisplayName());
        map.put("description", cmd.getCommand().getDescription());
        map.put("observable", cmd.getCommand().getObservable());
        map.put("parameterCount", cmd.getCommand().getParameter().size());
        map.put("responseCount", cmd.getCommand().getResponse().size());
        return map;
    }
}
