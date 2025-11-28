package com.anode.sila.examples.basic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Basic example application demonstrating SiLA Spring Boot Starter usage.
 * <p>
 * This application demonstrates:
 * <ul>
 *   <li>Auto-configuration of SiLA connection manager</li>
 *   <li>Property-based server configuration</li>
 *   <li>Event-driven connection handling</li>
 *   <li>Service injection and usage</li>
 * </ul>
 * <p>
 * Configure servers in application.yml and run the application.
 * The starter will automatically connect to configured servers on startup.
 */
@SpringBootApplication
public class BasicExampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(BasicExampleApplication.class, args);
    }
}
