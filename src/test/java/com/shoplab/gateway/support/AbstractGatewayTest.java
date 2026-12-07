package com.shoplab.gateway.support;

import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

/** Starts the gateway on a real port with every default route pointing to one in-process destination stub. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
// Declared here and not as dynamic properties, so that a subclass can point one route somewhere else.
@TestPropertySource(properties = {
        "shoplab.gateway.routes.chat.uri=${test.destination.url}",
        "shoplab.gateway.routes.documents.uri=${test.destination.url}",
        "shoplab.gateway.routes.knowledge.uri=${test.destination.url}",
        "shoplab.gateway.routes.eval.uri=${test.destination.url}",
        "shoplab.gateway.routes.assistant.uri=${test.destination.url}"})
public abstract class AbstractGatewayTest {

    protected static final StubDestination DESTINATION = StubDestination.start("destination");

    @Value("${local.server.port}")
    protected int port;

    protected WebTestClient client;

    @DynamicPropertySource
    static void destination(DynamicPropertyRegistry registry) {
        registry.add("test.destination.url", DESTINATION::url);
    }

    @BeforeEach
    void createClient() {
        DESTINATION.reset();
        client = WebTestClient.bindToServer()
                .baseUrl(baseUrl())
                .responseTimeout(Duration.ofSeconds(20))
                .build();
    }

    @AfterEach
    void resetDestination() {
        DESTINATION.reset();
    }

    protected String baseUrl() {
        return "http://127.0.0.1:" + port;
    }
}
