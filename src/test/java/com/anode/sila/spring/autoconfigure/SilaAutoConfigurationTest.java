package com.anode.sila.spring.autoconfigure;

import com.anode.sila.context.ConnectionManager;
import com.anode.sila.spring.config.SilaProperties;
import com.anode.sila.spring.service.SilaConnectionService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for SilaAutoConfiguration.
 */
class SilaAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(SilaAutoConfiguration.class));

    @Test
    void testAutoConfigurationLoads() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(ConnectionManager.class);
            assertThat(context).hasSingleBean(SilaConnectionService.class);
            assertThat(context).hasSingleBean(SilaProperties.class);
        });
    }

    @Test
    void testConnectionManagerBeanCreated() {
        contextRunner.run(context -> {
            ConnectionManager manager = context.getBean(ConnectionManager.class);
            assertThat(manager).isNotNull();
            assertThat(manager).isSameAs(ConnectionManager.getInstance());
        });
    }

    @Test
    void testSilaConnectionServiceBeanCreated() {
        contextRunner.run(context -> {
            SilaConnectionService service = context.getBean(SilaConnectionService.class);
            assertThat(service).isNotNull();
        });
    }

    @Test
    void testWithCustomConnectionManagerBean() {
        contextRunner
                .withUserConfiguration(CustomConnectionManagerConfiguration.class)
                .run(context -> {
                    assertThat(context).hasSingleBean(ConnectionManager.class);
                    ConnectionManager manager = context.getBean(ConnectionManager.class);
                    // Should use the custom bean
                    assertThat(manager).isNotNull();
                });
    }

    @Test
    void testAutoConnectDisabled() {
        contextRunner
                .withPropertyValues("sila.auto-connect=false")
                .run(context -> {
                    SilaProperties properties = context.getBean(SilaProperties.class);
                    assertThat(properties.isAutoConnect()).isFalse();
                });
    }

    @Test
    void testWithServerConfiguration() {
        contextRunner
                .withPropertyValues(
                        "sila.auto-connect=false",
                        "sila.servers[0].host=localhost",
                        "sila.servers[0].port=50051"
                )
                .run(context -> {
                    SilaProperties properties = context.getBean(SilaProperties.class);
                    assertThat(properties.getServers()).hasSize(1);

                    SilaConnectionService service = context.getBean(SilaConnectionService.class);
                    assertThat(service).isNotNull();
                });
    }

    @Configuration
    static class CustomConnectionManagerConfiguration {
        @Bean
        public ConnectionManager connectionManager() {
            return ConnectionManager.getInstance();
        }
    }
}
