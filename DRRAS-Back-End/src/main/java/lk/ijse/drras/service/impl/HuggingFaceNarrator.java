package lk.ijse.drras.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lk.ijse.drras.service.ModelNarrator;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class HuggingFaceNarrator implements ModelNarrator {

    private static final Logger log = LoggerFactory.getLogger(HuggingFaceNarrator.class);

    private final ObjectMapper objectMapper;

    @Value("${huggingface.api.url:}")
    private String huggingFaceApiUrl;

    @Value("${huggingface.api.key:}")
    private String huggingFaceApiKey;

    @Value("${huggingface.model:}")
    private String huggingFaceModel;

    @Override
    public boolean configured() {
        return present(huggingFaceApiKey) && present(huggingFaceApiUrl) && present(huggingFaceModel);
    }

    @Override
    public String narrate(String redactedBrief, String userMessage) {
        if (!configured()) {
            return null;
        }
        try {
            RestClient client = RestClient.builder()
                    .baseUrl(huggingFaceApiUrl)
                    .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + huggingFaceApiKey)
                    .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .build();
            String response = client.post()
                    .body(requestBody(huggingFaceModel, redactedBrief, userMessage))
                    .retrieve()
                    .body(String.class);
            if (response == null || response.isBlank()) {
                return null;
            }
            JsonNode content = objectMapper.readTree(response)
                    .path("choices")
                    .path(0)
                    .path("message")
                    .path("content");
            if (content.isMissingNode() || content.isNull() || content.asText().isBlank()) {
                return null;
            }
            return content.asText();
        } catch (Exception exception) {
            log.warn("Optional decision-support narration failed");
            return null;
        }
    }

    static Map<String, Object> requestBody(String model, String brief, String userMessage) {
        Map<String, Object> systemMessage = new LinkedHashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", systemPrompt(brief));

        Map<String, Object> question = new LinkedHashMap<>();
        question.put("role", "user");
        question.put("content", redact(userMessage));

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("messages", List.of(systemMessage, question));
        body.put("temperature", 0.2);
        body.put("max_tokens", 700);
        body.put("stream", false);
        return body;
    }

    static String systemPrompt(String brief) {
        return """
                You narrate only the decision-support brief below.
                Do not add disasters, victims, stock, shelters, deployments, or locations that are not in the brief.
                Do not claim that a reservation, allocation, transfer, or rescue was performed.
                If the brief says data is insufficient, say that.
                Do not include phone numbers, contact names, donor identities, or coordinates.

                Brief:
                %s
                """.formatted(redact(brief));
    }

    static String redact(String value) {
        if (value == null) {
            return "";
        }
        return value.replaceAll("(?<!\\d)\\+?[0-9]{10}(?!\\d)", "[redacted-phone]");
    }

    private static boolean present(String value) {
        return value != null && !value.isBlank();
    }
}
