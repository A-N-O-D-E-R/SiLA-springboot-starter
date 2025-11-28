# SiLA Spring Boot Starter

Spring Boot starter for seamless integration of the SiLA Command API with Spring applications.

## Features

- ✅ **Auto-configuration** - Automatic setup of ConnectionManager and services
- ✅ **Property-based configuration** - Configure servers in application.yml/properties
- ✅ **Auto-connection** - Automatically connect to servers on startup
- ✅ **Spring Events** - Listen to connection changes using @EventListener
- ✅ **Service Layer** - Spring-friendly API with dependency injection
- ✅ **Production-ready** - Proper logging, error handling, and lifecycle management

## Quick Start

### 1. Add Dependency

Add to your `pom.xml`:

```xml
<dependency>
    <groupId>com.anode</groupId>
    <artifactId>sila-spring-boot-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2. Configure Servers

Add to your `application.yml`:

```yaml
sila:
  auto-connect: true
  servers:
    - host: localhost
      port: 50051
      name: Test Server
```

### 3. Use in Your Application

```java
@Service
public class MyService {

    @Autowired
    private SilaConnectionService silaService;

    public void listCommands(UUID serverUuid) {
        ServerContext server = silaService.getServer(serverUuid);
        for (FeatureContext feature : server.getFeatureCtxList()) {
            for (CommandContext cmd : feature.getCommandCtxList()) {
                System.out.println(cmd.getDisplayName());
            }
        }
    }
}
```

## Configuration

### Application Properties

Configure SiLA servers in `application.yml` or `application.properties`:

#### YAML Format

```yaml
sila:
  # Enable auto-connection on startup (default: true)
  auto-connect: true

  # Allow unsecure connections - NOT for production! (default: false)
  allow-unsecure-connection: false

  # Enable Spring event publishing (default: true)
  enable-events: true

  # Server configurations
  servers:
    - host: localhost
      port: 50051
      name: Local Server
      auto-connect: true

    - host: 192.168.1.100
      port: 50052
      name: Remote Server
      certificate: |
        -----BEGIN CERTIFICATE-----
        ... your certificate here ...
        -----END CERTIFICATE-----
```

#### Properties Format

```properties
sila.auto-connect=true
sila.allow-unsecure-connection=false
sila.enable-events=true

sila.servers[0].host=localhost
sila.servers[0].port=50051
sila.servers[0].name=Local Server
sila.servers[0].auto-connect=true

sila.servers[1].host=192.168.1.100
sila.servers[1].port=50052
sila.servers[1].name=Remote Server
```

### Configuration Properties

| Property | Type | Default | Description |
|----------|------|---------|-------------|
| `sila.auto-connect` | boolean | `true` | Auto-connect to servers on startup |
| `sila.allow-unsecure-connection` | boolean | `false` | Allow unsecure connections (testing only) |
| `sila.enable-events` | boolean | `true` | Enable Spring event publishing |
| `sila.servers[].host` | String | - | Server hostname or IP |
| `sila.servers[].port` | int | `50051` | Server port |
| `sila.servers[].name` | String | - | Optional server name |
| `sila.servers[].certificate` | String | - | Optional self-signed certificate |
| `sila.servers[].auto-connect` | Boolean | `null` | Override global auto-connect |

## Usage Examples

### Inject SilaConnectionService

```java
@RestController
@RequestMapping("/api/sila")
public class SilaController {

    private final SilaConnectionService silaService;

    @Autowired
    public SilaController(SilaConnectionService silaService) {
        this.silaService = silaService;
    }

    @GetMapping("/servers")
    public List<ServerInfo> getServers() {
        return silaService.getAllServers().stream()
            .map(ctx -> new ServerInfo(
                ctx.getServerUuid(),
                ctx.isOnline(),
                ctx.getFeatureCtxList().size()
            ))
            .collect(Collectors.toList());
    }

    @PostMapping("/connect")
    public UUID connectToServer(@RequestParam String host, @RequestParam int port)
            throws Exception {
        return silaService.connect(host, port);
    }

    @DeleteMapping("/disconnect/{uuid}")
    public void disconnect(@PathVariable UUID uuid) {
        silaService.disconnect(uuid);
    }
}
```

### Listen to Connection Events

```java
@Component
public class SilaEventListener {

    private static final Logger log = LoggerFactory.getLogger(SilaEventListener.class);

    @EventListener
    public void onServerConnected(SilaServerConnectedEvent event) {
        ServerContext server = event.getServerContext();
        log.info("Server connected: {}", server.getServerUuid());

        // List all features
        server.getFeatureCtxList().forEach(feature ->
            log.info("  Feature: {}", feature.getDisplayName())
        );
    }

    @EventListener
    public void onServerStateChanged(SilaServerStateChangedEvent event) {
        ServerContext server = event.getServerContext();
        log.info("Server {} is now {}",
            server.getServerUuid(),
            server.isOnline() ? "ONLINE" : "OFFLINE"
        );
    }
}
```

### Access ConnectionManager Directly

For advanced use cases, access the ConnectionManager directly:

```java
@Service
public class AdvancedSilaService {

    @Autowired
    private SilaConnectionService silaService;

    public void performAdvancedOperation() {
        ConnectionManager manager = silaService.getConnectionManager();
        ServerManager serverManager = manager.getServerManager();

        // Use ServerCallManager for command execution
        // ... advanced operations ...
    }
}
```

### Execute Commands

```java
@Service
public class CommandExecutionService {

    @Autowired
    private SilaConnectionService silaService;

    public String executeCommand(UUID serverUuid, String featureFqi, String commandId) {
        // Get the command context
        CommandContext cmd = silaService.getCommand(serverUuid, featureFqi, commandId);

        if (cmd == null) {
            throw new IllegalArgumentException("Command not found");
        }

        // Build and execute command using ServerManager
        ConnectionManager manager = silaService.getConnectionManager();
        ServerManager serverManager = manager.getServerManager();

        // Use SiLA library to execute
        // ... command execution logic ...

        return "Command executed";
    }
}
```

### Programmatic Connection Management

```java
@Service
public class DynamicConnectionService {

    @Autowired
    private SilaConnectionService silaService;

    public UUID connectToNewServer(String host, int port, String certificate)
            throws Exception {
        if (certificate != null && !certificate.isBlank()) {
            return silaService.connect(host, port, certificate);
        } else {
            return silaService.connect(host, port);
        }
    }

    public void disconnectAll() {
        silaService.getAllServers().forEach(server ->
            silaService.disconnect(server.getServerUuid())
        );
    }

    public void scanForServers() {
        silaService.scanNetwork();
    }
}
```

### Using with @ConfigurationProperties

Create type-safe configuration:

```java
@Configuration
@ConfigurationProperties(prefix = "app.sila")
public class AppSilaConfig {

    private String defaultServer;
    private int timeout = 30000;

    // Getters and setters...
}
```

```yaml
app:
  sila:
    default-server: localhost:50051
    timeout: 30000

sila:
  servers:
    - host: localhost
      port: 50051
```

## Auto-Configuration

The starter automatically configures:

1. **ConnectionManager** - Singleton SiLA connection manager
2. **SilaConnectionService** - Spring service for connection management
3. **Event Publishing** - Automatic Spring event publishing
4. **Auto-Connection** - Connects to configured servers on startup

### Disable Auto-Configuration

To disable the auto-configuration:

```properties
spring.autoconfigure.exclude=com.anode.sila.spring.autoconfigure.SilaAutoConfiguration
```

Then configure beans manually:

```java
@Configuration
public class CustomSilaConfig {

    @Bean
    public ConnectionManager connectionManager() {
        return ConnectionManager.getInstance();
    }

    @Bean
    public SilaConnectionService silaConnectionService(
            ConnectionManager manager,
            SilaProperties properties,
            ApplicationEventPublisher publisher) {
        return new SilaConnectionService(manager, properties, publisher);
    }
}
```

## Events

The starter publishes two Spring events:

### SilaServerConnectedEvent

Published when a new server connection is established.

```java
@EventListener
public void onConnect(SilaServerConnectedEvent event) {
    ServerContext server = event.getServerContext();
    // Handle new connection
}
```

### SilaServerStateChangedEvent

Published when a server's connection state changes (online/offline).

```java
@EventListener
public void onStateChange(SilaServerStateChangedEvent event) {
    ServerContext server = event.getServerContext();
    boolean online = server.isOnline();
    // Handle state change
}
```

## API Reference

### SilaConnectionService

Main service for SiLA connection management.

**Methods:**

- `UUID connect(String host, int port)` - Connect to server
- `UUID connect(String host, int port, String cert)` - Connect with certificate
- `void disconnect(UUID serverUuid)` - Disconnect from server
- `ServerContext getServer(UUID serverUuid)` - Get server context
- `Collection<ServerContext> getAllServers()` - Get all servers
- `FeatureContext getFeature(UUID serverUuid, String fqi)` - Get feature
- `CommandContext getCommand(UUID serverUuid, String featureFqi, String cmdId)` - Get command
- `void scanNetwork()` - Scan for SiLA servers
- `ConnectionManager getConnectionManager()` - Get underlying manager

## Testing

### Integration Tests

```java
@SpringBootTest
@TestPropertySource(properties = {
    "sila.auto-connect=false"
})
class SilaIntegrationTest {

    @Autowired
    private SilaConnectionService silaService;

    @Test
    void testConnection() throws Exception {
        UUID uuid = silaService.connect("localhost", 50051);
        assertNotNull(uuid);

        ServerContext server = silaService.getServer(uuid);
        assertNotNull(server);
        assertTrue(server.isOnline());
    }
}
```

### Mock Configuration

```java
@TestConfiguration
static class MockSilaConfig {

    @Bean
    @Primary
    public SilaConnectionService mockSilaService() {
        return Mockito.mock(SilaConnectionService.class);
    }
}
```

## Dependencies

- Spring Boot 3.2.0+
- SiLA Command API 1.0.0
- Java 17+

## Build

```bash
mvn clean install
```

## License

See LICENSE file for details.

## Support

For issues and questions, please refer to the SiLA Command API documentation.
