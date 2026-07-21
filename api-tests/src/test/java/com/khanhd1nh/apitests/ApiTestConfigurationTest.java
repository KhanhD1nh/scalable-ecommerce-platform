package com.khanhd1nh.apitests;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ApiTestConfigurationTest {

    @Test
    void defaultGatewayBaseUrlIsConfigured() {
        String baseUrl = System.getProperty("api.base-url", "http://localhost:8080");

        assertThat(baseUrl).startsWith("http");
    }
}
