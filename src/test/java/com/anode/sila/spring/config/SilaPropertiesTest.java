package com.anode.sila.spring.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for SilaProperties configuration.
 */
class SilaPropertiesTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(TestConfiguration.class);

    @Configuration
    @EnableConfigurationProperties(SilaProperties.class)
    static class TestConfiguration {
    }

    @Test
    void testDefaultValues() {
        contextRunner.run(context -> {
            SilaProperties properties = context.getBean(SilaProperties.class);

            assertThat(properties.isAutoConnect()).isTrue();
            assertThat(properties.isAllowUnsecureConnection()).isFalse();
            assertThat(properties.isEnableEvents()).isTrue();
            assertThat(properties.getServers()).isEmpty();
        });
    }

    @Test
    void testAutoConnectConfiguration() {
        contextRunner
                .withPropertyValues("sila.auto-connect=false")
                .run(context -> {
                    SilaProperties properties = context.getBean(SilaProperties.class);
                    assertThat(properties.isAutoConnect()).isFalse();
                });
    }

    @Test
    void testAllowUnsecureConnection() {
        contextRunner
                .withPropertyValues("sila.allow-unsecure-connection=true")
                .run(context -> {
                    SilaProperties properties = context.getBean(SilaProperties.class);
                    assertThat(properties.isAllowUnsecureConnection()).isTrue();
                });
    }

    @Test
    void testEnableEvents() {
        contextRunner
                .withPropertyValues("sila.enable-events=false")
                .run(context -> {
                    SilaProperties properties = context.getBean(SilaProperties.class);
                    assertThat(properties.isEnableEvents()).isFalse();
                });
    }

    @Test
    void testServerConfiguration() {
        contextRunner
                .withPropertyValues(
                        "sila.servers[0].host=localhost",
                        "sila.servers[0].port=50051",
                        "sila.servers[0].name=Test Server",
                        "sila.servers[0].auto-connect=true"
                )
                .run(context -> {
                    SilaProperties properties = context.getBean(SilaProperties.class);

                    assertThat(properties.getServers()).hasSize(1);

                    SilaProperties.ServerConfig server = properties.getServers().get(0);
                    assertThat(server.getHost()).isEqualTo("localhost");
                    assertThat(server.getPort()).isEqualTo(50051);
                    assertThat(server.getName()).isEqualTo("Test Server");
                    assertThat(server.getAutoConnect()).isTrue();
                });
    }

    @Test
    void testMultipleServers() {
        contextRunner
                .withPropertyValues(
                        "sila.servers[0].host=localhost",
                        "sila.servers[0].port=50051",
                        "sila.servers[1].host=192.168.1.100",
                        "sila.servers[1].port=50052"
                )
                .run(context -> {
                    SilaProperties properties = context.getBean(SilaProperties.class);
                    assertThat(properties.getServers()).hasSize(2);

                    assertThat(properties.getServers().get(0).getHost()).isEqualTo("localhost");
                    assertThat(properties.getServers().get(1).getHost()).isEqualTo("192.168.1.100");
                });
    }

    @Test
    void testServerWithCertificate() {
        String certificate = "-----BEGIN CERTIFICATE-----\nMIID...\n-----END CERTIFICATE-----";

        contextRunner
                .withPropertyValues(
                        "sila.servers[0].host=secure-server",
                        "sila.servers[0].certificate=" + certificate
                )
                .run(context -> {
                    SilaProperties properties = context.getBean(SilaProperties.class);

                    SilaProperties.ServerConfig server = properties.getServers().get(0);
                    assertThat(server.getCertificate()).isEqualTo(certificate);
                });
    }

    @Test
    void testServerDefaultPort() {
        contextRunner
                .withPropertyValues("sila.servers[0].host=localhost")
                .run(context -> {
                    SilaProperties properties = context.getBean(SilaProperties.class);

                    SilaProperties.ServerConfig server = properties.getServers().get(0);
                    assertThat(server.getPort()).isEqualTo(50051);
                });
    }

    @Test
    void testServerAutoConnectInheritance() {
        contextRunner
                .withPropertyValues(
                        "sila.auto-connect=false",
                        "sila.servers[0].host=localhost"
                )
                .run(context -> {
                    SilaProperties properties = context.getBean(SilaProperties.class);

                    SilaProperties.ServerConfig server = properties.getServers().get(0);
                    // Should inherit global auto-connect setting
                    assertThat(server.shouldAutoConnect(properties.isAutoConnect())).isFalse();
                });
    }

    @Test
    void testServerAutoConnectOverride() {
        contextRunner
                .withPropertyValues(
                        "sila.auto-connect=false",
                        "sila.servers[0].host=localhost",
                        "sila.servers[0].auto-connect=true"
                )
                .run(context -> {
                    SilaProperties properties = context.getBean(SilaProperties.class);

                    SilaProperties.ServerConfig server = properties.getServers().get(0);
                    // Should override global setting
                    assertThat(server.shouldAutoConnect(properties.isAutoConnect())).isTrue();
                });
    }
}
