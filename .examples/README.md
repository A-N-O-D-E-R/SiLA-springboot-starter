# SiLA Spring Boot Starter - Examples

This directory contains example applications demonstrating how to use the SiLA Spring Boot Starter.

## Examples

### 1. Basic Example (`basic-example/`)

A simple command-line application demonstrating:
- Auto-configuration and auto-connection
- Event-driven architecture with `@EventListener`
- Service injection with `@Autowired`
- Displaying server, feature, and command information

**Run:**
```bash
cd basic-example
mvn spring-boot:run
```

**Features:**
- Connects to configured servers on startup
- Logs detailed server information
- Displays features, commands, and properties
- Demonstrates event handling

### 2. REST API Example (`rest-api-example/`)

A RESTful web service for managing SiLA connections:
- Dynamic server connection/disconnection
- Browse servers, features, and commands via REST
- JSON responses for easy integration

**Run:**
```bash
cd rest-api-example
mvn spring-boot:run
```

**Endpoints:**

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/servers` | List all connected servers |
| GET | `/api/servers/{uuid}` | Get server details |
| POST | `/api/servers` | Connect to a new server |
| DELETE | `/api/servers/{uuid}` | Disconnect from server |
| GET | `/api/servers/{uuid}/features` | List server features |
| GET | `/api/servers/{uuid}/features/{fqi}/commands` | List feature commands |
| POST | `/api/servers/scan` | Scan network for servers |

**Example Requests:**

```bash
# List all servers
curl http://localhost:8080/api/servers

# Connect to a server
curl -X POST http://localhost:8080/api/servers \
  -H "Content-Type: application/json" \
  -d '{"host":"localhost","port":50051,"name":"My Server"}'

# Get server features
curl http://localhost:8080/api/servers/{uuid}/features

# Disconnect
curl -X DELETE http://localhost:8080/api/servers/{uuid}
```

## Prerequisites

1. **Java 17+** installed
2. **Maven 3.6+** installed
3. **SiLA Server** running (for actual connections)
   - Or configure `auto-connect: false` to explore without a server

## Configuration

Each example has an `application.yml` file. Configure SiLA servers:

```yaml
sila:
  auto-connect: true
  servers:
    - host: localhost
      port: 50051
      name: Test Server
```

## Building All Examples

```bash
# From this directory
cd basic-example && mvn clean package && cd ..
cd rest-api-example && mvn clean package && cd ..
```

## Running

### Basic Example

```bash
cd basic-example
mvn spring-boot:run
```

### REST API Example

```bash
cd rest-api-example
mvn spring-boot:run
```

Then visit http://localhost:8080/api/servers in your browser or use curl.

## Testing REST API

### Using curl

```bash
# List servers
curl http://localhost:8080/api/servers | jq

# Connect to server
curl -X POST http://localhost:8080/api/servers \
  -H "Content-Type: application/json" \
  -d '{
    "host": "localhost",
    "port": 50051,
    "name": "Test Server"
  }' | jq

# Get server details
curl http://localhost:8080/api/servers/{uuid} | jq

# Get features
curl http://localhost:8080/api/servers/{uuid}/features | jq

# Scan network
curl -X POST http://localhost:8080/api/servers/scan | jq
```

### Using Postman

Import the following collection:

1. Create new request: `GET http://localhost:8080/api/servers`
2. Create new request: `POST http://localhost:8080/api/servers`
   - Body: Raw JSON
   ```json
   {
     "host": "localhost",
     "port": 50051,
     "name": "My Server"
   }
   ```

## Customization

### Add Your Own Logic

In the basic example, modify `SilaInfoService` to:
- Execute commands
- Read properties
- Process metadata

In the REST API example, add controllers for:
- Command execution
- Property reading
- Real-time updates (WebSocket)

### Event Handling

Create your own event listeners:

```java
@Component
public class MyEventHandler {

    @EventListener
    public void onServerConnected(SilaServerConnectedEvent event) {
        // Your custom logic
    }

    @EventListener
    public void onServerStateChanged(SilaServerStateChangedEvent event) {
        // Your custom logic
    }
}
```

## Troubleshooting

### No servers connected

- Check that `sila.servers` is configured in `application.yml`
- Verify the SiLA server is running
- Check logs for connection errors
- Try setting `allow-unsecure-connection: true` for testing

### Port already in use (REST API example)

Change the port in `application.yml`:

```yaml
server:
  port: 8081
```

### Connection refused

- Verify server host and port
- Check firewall settings
- Ensure SiLA server is running

## Next Steps

1. **Explore the code** - Read through the example source files
2. **Customize** - Modify examples to fit your needs
3. **Integrate** - Use the starter in your own Spring Boot applications
4. **Extend** - Add command execution, property reading, etc.

## Resources

- [SiLA Spring Boot Starter README](../sila-spring-boot-starter/README.md)
- [SiLA Command API README](../sila-command-api/README.md)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
