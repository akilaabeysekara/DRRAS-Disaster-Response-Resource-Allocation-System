package lk.ijse.drras.service.assistant;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class HuggingFaceNarratorTest {

    @Test
    void invalidAndRateLimitedResponsesReturnNull() throws Exception {
        assertThat(narrate(response("200 OK", "{\"choices\":[]}"))).isNull();
        assertThat(narrate(response("429 Too Many Requests", "{\"error\":\"slow down\"}"))).isNull();
    }

    @Test
    void percentSignsInRecordedTextDoNotBreakNarration() throws Exception {
        String brief = "Rain is 100% recorded in Colombo.";
        assertThat(HuggingFaceNarrator.systemPrompt(brief)).contains(brief);
        assertThat(HuggingFaceNarrator.requestBody("test-model", brief, "what does 100% mean?").toString())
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

            HuggingFaceNarrator narrator = narrator("http://127.0.0.1:" + socket.getLocalPort() + "/");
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

    private static HuggingFaceNarrator narrator(String url) {
        HuggingFaceNarrator narrator = new HuggingFaceNarrator(new ObjectMapper());
        ReflectionTestUtils.setField(narrator, "huggingFaceApiUrl", url);
        ReflectionTestUtils.setField(narrator, "huggingFaceApiKey", "test-token");
        ReflectionTestUtils.setField(narrator, "huggingFaceModel", "test-model");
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
