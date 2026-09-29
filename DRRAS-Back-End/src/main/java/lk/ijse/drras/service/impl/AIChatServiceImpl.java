package lk.ijse.drras.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lk.ijse.drras.service.AIChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AIChatServiceImpl implements AIChatService {

    private final ObjectMapper objectMapper;


    // CONFIGURATION


    @Value("${drras.api.base-url}")
    private String drrasApiBaseUrl;

    @Value("${huggingface.api.url}")
    private String huggingFaceApiUrl;

    @Value("${huggingface.api.key:}")
    private String huggingFaceApiKey;

    @Value("${huggingface.model}")
    private String huggingFaceModel;


    // MAIN CHAT METHOD


    @Override
    public String chat(
            String message,
            String authorizationHeader
    ) {

        // Check Hugging Face configuration
        if (huggingFaceApiKey == null ||
                huggingFaceApiKey.isBlank()) {

            return "AI service is not configured. "
                    + "Please configure the HF_TOKEN environment variable.";
        }


        // Collect information from DRRAS APIs
        String drrasContext =
                collectDRRASInformation(authorizationHeader);


        // Build system prompt
        String systemPrompt =
                buildSystemPrompt(drrasContext);


        // Send request to Hugging Face
        return callHuggingFace(
                systemPrompt,
                message
        );
    }


    // COLLECT DRRAS INFORMATION

    private String collectDRRASInformation(
            String authorizationHeader
    ) {

        StringBuilder context =
                new StringBuilder();

        context.append(
                "CURRENT DRRAS SYSTEM INFORMATION\n\n"
        );


        // DISASTER EVENTS

        context.append(
                "=== DISASTER EVENTS ===\n"
        );

        context.append(
                callDRRASApi(
                        "/api/v1/disaster-events",
                        authorizationHeader
                )
        );



        // ALERTS


        context.append(
                "\n\n=== ALERTS ===\n"
        );

        context.append(
                callDRRASApi(
                        "/api/v1/alerts",
                        authorizationHeader
                )
        );



        // DAMAGE REPORTS


        context.append(
                "\n\n=== DAMAGE REPORTS ===\n"
        );

        context.append(
                callDRRASApi(
                        "/api/v1/damage-reports",
                        authorizationHeader
                )
        );



        // DISASTER ZONES


        context.append(
                "\n\n=== DISASTER ZONES ===\n"
        );

        context.append(
                callDRRASApi(
                        "/api/v1/disaster-zones",
                        authorizationHeader
                )
        );



        // VICTIM REQUESTS

        context.append(
                "\n\n=== VICTIM REQUESTS ===\n"
        );

        context.append(
                callDRRASApi(
                        "/api/v1/victim-requests",
                        authorizationHeader
                )
        );


        // SHELTERS

        context.append(
                "\n\n=== SHELTERS ===\n"
        );

        context.append(
                callDRRASApi(
                        "/api/v1/shelters",
                        authorizationHeader
                )
        );



        // RESOURCES


        context.append(
                "\n\n=== RESOURCES ===\n"
        );

        context.append(
                callDRRASApi(
                        "/api/v1/resources",
                        authorizationHeader
                )
        );


        return context.toString();
    }


    // CALL DRRAS API

    private String callDRRASApi(
            String endpoint,
            String authorizationHeader
    ) {

        try {

            RestClient restClient =
                    RestClient.builder()
                            .baseUrl(drrasApiBaseUrl)
                            .build();


            RestClient.RequestHeadersSpec<?> request =
                    restClient
                            .get()
                            .uri(endpoint)
                            .accept(MediaType.APPLICATION_JSON);


            // Forward JWT token
            if (authorizationHeader != null &&
                    !authorizationHeader.isBlank()) {

                request.header(
                        HttpHeaders.AUTHORIZATION,
                        authorizationHeader
                );
            }


            String response =
                    request
                            .retrieve()
                            .body(String.class);


            if (response == null ||
                    response.isBlank()) {

                return "No data available.";
            }


            return response;


        } catch (Exception e) {

            return "Unable to retrieve data from "
                    + endpoint
                    + ".";
        }
    }



    // BUILD AI SYSTEM PROMPT


    private String buildSystemPrompt(
            String drrasContext
    ) {

        return """
                You are the DRRAS AI Assistant.

                DRRAS means Disaster Response and Resource Allocation System.

                You assist users with information from the DRRAS
                disaster-management system.

                IMPORTANT RULES:

                1. Use the provided DRRAS system information
                   as your primary source.

                2. Do NOT invent disaster events.

                3. Do NOT invent victim requests.

                4. Do NOT invent shelters.

                5. Do NOT invent resources.

                6. Do NOT invent alerts.

                7. Do NOT invent damage reports.

                8. If the requested information does not exist
                   in the provided DRRAS data, say that the information
                   is not available.

                9. You may summarize and explain the provided data.

                10. When appropriate, mention IDs, locations,
                    statuses, severity levels, disaster types,
                    conditions, and other relevant information.

                11. Keep answers clear and useful.

                12. Do not claim that an operation was performed
                    unless the DRRAS backend actually performed it.

                13. You are an information assistant.
                    Do not make decisions on behalf of disaster
                    management officials.

                CURRENT DRRAS SYSTEM DATA:

                %s

                """.formatted(drrasContext);
    }



    // CALL HUGGING FACE


    private String callHuggingFace(
            String systemPrompt,
            String userMessage
    ) {

        try {

            RestClient restClient =
                    RestClient.builder()
                            .baseUrl(huggingFaceApiUrl)
                            .defaultHeader(
                                    HttpHeaders.AUTHORIZATION,
                                    "Bearer " + huggingFaceApiKey
                            )
                            .defaultHeader(
                                    HttpHeaders.CONTENT_TYPE,
                                    MediaType.APPLICATION_JSON_VALUE
                            )
                            .build();



            // SYSTEM MESSAGE

            Map<String, Object> systemMessage =
                    new LinkedHashMap<>();

            systemMessage.put(
                    "role",
                    "system"
            );

            systemMessage.put(
                    "content",
                    systemPrompt
            );



            // USER MESSAGE


            Map<String, Object> userMessageObject =
                    new LinkedHashMap<>();

            userMessageObject.put(
                    "role",
                    "user"
            );

            userMessageObject.put(
                    "content",
                    userMessage
            );



            // REQUEST BODY


            Map<String, Object> requestBody =
                    new LinkedHashMap<>();

            requestBody.put(
                    "model",
                    huggingFaceModel
            );

            requestBody.put(
                    "messages",
                    List.of(
                            systemMessage,
                            userMessageObject
                    )
            );

            requestBody.put(
                    "temperature",
                    0.2
            );

            requestBody.put(
                    "max_tokens",
                    700
            );

            requestBody.put(
                    "stream",
                    false
            );



            // SEND REQUEST


            String response =
                    restClient
                            .post()
                            .body(requestBody)
                            .retrieve()
                            .body(String.class);



            // PARSE RESPONSE


            JsonNode root =
                    objectMapper.readTree(response);


            JsonNode content =
                    root
                            .path("choices")
                            .path(0)
                            .path("message")
                            .path("content");


            if (content.isMissingNode() ||
                    content.isNull()) {

                return "The AI service returned an "
                        + "unexpected response.";
            }


            return content.asText();


        } catch (Exception e) {

            return "Unable to connect to the AI service. "
                    + "Please check the Hugging Face configuration "
                    + "and try again.";
        }
    }
}