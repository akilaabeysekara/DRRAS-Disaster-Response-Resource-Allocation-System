package lk.ijse.drras.service.assistant;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.convert.ApplicationConversionService;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class GroqNarratorTest {

    @Test
    void missingGroqKeyDisablesNarration() {
        new ApplicationContextRunner()
                .withInitializer(context -> context.getBeanFactory().setConversionService(ApplicationConversionService.getSharedInstance()))
                .withBean(ObjectMapper.class, ObjectMapper::new)
                .withBean(GroqNarrator.class)
                .withPropertyValues("groq.api.key=", "groq.api.model=test-model", "groq.api.base-url=http://localhost")
                .run(context -> {
                    GroqNarrator narrator = context.getBean(GroqNarrator.class);
                    assertThat(narrator.configured()).isFalse();
                    assertThat(narrator.narrate("brief", "question")).isNull();
                });
    }

    @Test
    void groqConfigurationSendsAuthenticatedChatCompletion() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        AtomicReference<String> authorization = new AtomicReference<>();
        AtomicReference<String> requestBody = new AtomicReference<>();
        server.createContext("/openai/v1/chat/completions", exchange -> {
            authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
            requestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] body = "{\"choices\":[{\"message\":{\"content\":\"Ready.\"}}]}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        try {
            new ApplicationContextRunner()
                    .withInitializer(context -> context.getBeanFactory().setConversionService(ApplicationConversionService.getSharedInstance()))
                    .withBean(ObjectMapper.class, ObjectMapper::new)
                    .withBean(GroqNarrator.class)
                    .withPropertyValues("groq.api.key=test-token", "groq.api.model=test-model",
                            "groq.api.base-url=http://127.0.0.1:" + server.getAddress().getPort() + "/openai/v1")
                    .run(context -> {
                        GroqNarrator narrator = context.getBean(GroqNarrator.class);
                        assertThat(narrator.configured()).isTrue();
                        assertThat(narrator.narrate("brief", "question")).isEqualTo("Ready.");
                    });
            assertThat(authorization.get()).isEqualTo("Bearer test-token");
            assertThat(requestBody.get()).contains("\"model\":\"test-model\"");
        } finally {
            server.stop(0);
        }
    }

    @Test
    void invalidAndRateLimitedResponsesReturnNull() throws Exception {
        assertThat(narrate(response("200 OK", "{\"choices\":[]}"))).isNull();
        assertThat(narrate(response("429 Too Many Requests", "{\"error\":\"slow down\"}"))).isNull();
    }

    @Test
    void percentSignsInRecordedTextDoNotBreakNarration() throws Exception {
        String brief = "Rain is 100% recorded in Colombo.";
        assertThat(GroqNarrator.systemPrompt(brief)).contains(brief);
        assertThat(GroqNarrator.requestBody("test-model", brief, "what does 100% mean?").toString())
                .contains("100% recorded")
                .contains("what does 100% mean?");

        String body = "{\"choices\":[{\"message\":{\"content\":\"Preparedness stays advisory.\"}}]}";
        assertThat(narrate(response("200 OK", body), brief, "what does 100% mean?"))
                .isEqualTo("Preparedness stays advisory.");
    }

    @Test
    void aUsableCompletionIsReturned() throws Exception {
        String body = "{\"choices\":[{\"message\":{\"content\":\"The recorded area needs official warnings.\"}}]}";
        assertThat(narrate(response("200 OK", body))).isEqualTo("The recorded area needs official warnings.");
    }

    @Test
    void aSilentServerTimesOut() throws Exception {
        try (ServerSocket socket = new ServerSocket(0)) {
            Thread server = new Thread(() -> {
                try (Socket client = socket.accept()) {
                    Thread.sleep(1_000);
                    client.close();
                } catch (Exception ignored) {
                    // The client is expected to give up first.
                }
            });
            server.setDaemon(true);
            server.start();

            GroqNarrator narrator = narrator("http://127.0.0.1:" + socket.getLocalPort() + "/");
            ReflectionTestUtils.setField(narrator, "connectTimeout", Duration.ofMillis(300));
            ReflectionTestUtils.setField(narrator, "readTimeout", Duration.ofMillis(300));

            assertThat(narrator.narrate("risk | district=Colombo", "What is recorded?")).isNull();
        }
    }

    private static String narrate(byte[] http) throws Exception {
        return narrate(http, "brief", "question");
    }

    private static String narrate(byte[] http, String brief, String question) throws Exception {
        try (ServerSocket socket = new ServerSocket(0)) {
            Thread server = new Thread(() -> {
                try (Socket client = socket.accept(); OutputStream out = client.getOutputStream()) {
                    out.write(http);
                    out.flush();
                } catch (Exception ignored) {
                    // The narrator treats a broken reply as no narration.
                }
            });
            server.setDaemon(true);
            server.start();
            return narrator("http://127.0.0.1:" + socket.getLocalPort() + "/").narrate(brief, question);
        }
    }

    private static GroqNarrator narrator(String url) {
        GroqNarrator narrator = new GroqNarrator(new ObjectMapper());
        ReflectionTestUtils.setField(narrator, "groqApiUrl", url);
        ReflectionTestUtils.setField(narrator, "groqApiKey", "test-token");
        ReflectionTestUtils.setField(narrator, "groqModel", "test-model");
        ReflectionTestUtils.setField(narrator, "connectTimeout", Duration.ofSeconds(2));
        ReflectionTestUtils.setField(narrator, "readTimeout", Duration.ofSeconds(2));
        return narrator;
    }

    private static byte[] response(String status, String body) {
        byte[] payload = body.getBytes(StandardCharsets.UTF_8);
        String headers = "HTTP/1.1 " + status + "\r\nContent-Length: " + payload.length + "\r\nConnection: close\r\n\r\n";
        byte[] head = headers.getBytes(StandardCharsets.UTF_8);
        byte[] http = new byte[head.length + payload.length];
        System.arraycopy(head, 0, http, 0, head.length);
        System.arraycopy(payload, 0, http, head.length, payload.length);
        return http;
    }
}
