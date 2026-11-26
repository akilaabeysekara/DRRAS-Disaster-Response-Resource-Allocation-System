package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.ChatRequest;
import lk.ijse.drras.service.OpenAIService;
import org.springframework.stereotype.Service;

@Service
public class OpenAIServiceImpl implements OpenAIService {

    static final String DEFAULT_REPLY =
            "I am the DRRAS disaster assistant. You can ask about alerts, disaster zones, shelters, rescue requests, weather, or donations.";

    @Override
    public String askAI(ChatRequest request) {

        if (request == null || request.getMessage() == null || request.getMessage().isBlank()) {
            return DEFAULT_REPLY;
        }

        String message = request.getMessage().toLowerCase();

        // greeting
        if (contains(message, "hello","hi","hey","good morning","good evening")) {
            return "Hello! I am the DRRAS disaster assistant. How can I help you?";
        }

        // disaster zones
        if (contains(message, "risk","danger","disaster zone","high risk","danger area","zone")) {
            return "High risk disaster zones are currently marked on the map. Flood and landslide zones are the most dangerous areas.";
        }

        // alerts
        if (contains(message, "alert","warning","danger alert","emergency alert","disaster alert")) {
            return "Active disaster alerts include heavy rainfall and possible flooding. Please follow official safety instructions.";
        }

        // weather
        if (contains(message, "weather","rain","temperature","wind","humidity")) {
            return "Weather conditions are monitored in real time. Please check the weather panel on the dashboard.";
        }

        // victim requests
        if (contains(message, "victim","help","rescue","people trapped","assistance","need help")) {
            return "Victim rescue requests are being processed. Rescue teams are being deployed to affected locations.";
        }

        // shelters
        if (contains(message, "shelter","safe place","evacuation center","refuge")) {
            return "Emergency shelters are available at schools, community halls, and relief centers.";
        }

        // donations
        if (contains(message, "donate","donation","support","help victims","contribute")) {
            return "You can donate food, water, medical supplies, or funds through the DRRAS donation portal.";
        }

        // map
        if (contains(message, "map","location","where","coordinates","gps")) {
            return "You can view disaster locations and affected zones on the live Google Map in the dashboard.";
        }

        // system info
        if (contains(message, "system","dashboard","platform","what is drras")) {
            return "DRRAS stands for Disaster Response and Resource Allocation System. It helps monitor disasters, manage resources, and coordinate rescue operations.";
        }

        // emergency advice
        if (contains(message, "emergency","what should i do","safety","evacuate")) {
            return "During emergencies, follow evacuation instructions, move to safe shelters, and stay updated through official alerts.";
        }

        return DEFAULT_REPLY;
    }

    private boolean contains(String message, String... keywords) {
        for (String k : keywords) {
            if (message.contains(k)) {
                return true;
            }
        }
        return false;
    }
}