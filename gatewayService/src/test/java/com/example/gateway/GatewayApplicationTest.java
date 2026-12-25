package com.example.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * The gateway context must boot even without a Consul agent (disabled here).
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.cloud.consul.discovery.enabled=false",
                "spring.cloud.consul.discovery.register=false"
        })
class GatewayApplicationTest {

    @Test
    void contextLoads() {
    }
}