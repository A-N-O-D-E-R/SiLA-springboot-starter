package com.anode.sila.examples.rest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * REST API example application for SiLA Spring Boot Starter.
 * <p>
 * This application provides a RESTful API to interact with SiLA servers:
 * <ul>
 *   <li>GET /api/servers - List all connected servers</li>
 *   <li>POST /api/servers - Connect to a new server</li>
 *   <li>DELETE /api/servers/{uuid} - Disconnect from a server</li>
 *   <li>GET /api/servers/{uuid}/features - List server features</li>
 *   <li>GET /api/servers/{uuid}/features/{fqi}/commands - List feature commands</li>
 * </ul>
 */
@SpringBootApplication
public class RestApiExampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(RestApiExampleApplication.class, args);
    }
}
