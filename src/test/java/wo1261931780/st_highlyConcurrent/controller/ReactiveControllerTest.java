package wo1261931780.st_highlyConcurrent.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ReactiveControllerTest {

    private final WebTestClient client = WebTestClient.bindToController(new ReactiveController()).build();

    @Test
    void hello_returnsMessageWithName() {
        client.get().uri("/api/hello?name=junw")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Hello, junw")
                .jsonPath("$.timestamp").isNumber();
    }

    @Test
    void delay_echoesDelayedMs() {
        client.get().uri("/api/delay/20")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.delayedMs").isEqualTo(20);
    }

    @Test
    void stream_returnsServerSentEvents() {
        byte[] body = client.get().uri("/api/stream?count=3")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM)
                .expectBody()
                .returnResult()
                .getResponseBody();

        String text = new String(body);
        assertTrue(text.contains("data: 1") || text.contains("data:1"), text);
        assertTrue(text.contains("data: 2") || text.contains("data:2"), text);
        assertTrue(text.contains("data: 3") || text.contains("data:3"), text);
    }
}
