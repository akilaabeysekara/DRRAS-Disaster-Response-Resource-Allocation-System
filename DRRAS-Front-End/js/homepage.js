// BACKEND API
const BACKEND_API_BASE = "http://localhost:8080/api/v1";


// Weather API
const WEATHER_API =
    "https://api.openweathermap.org/data/2.5/weather?q=Galle&appid=a8ff4af4c59fc6ea6deb429866250059&units=metric";


// INITIALIZE PAGE
document.addEventListener("DOMContentLoaded", () => {
    loadWeather();
    loadDisasterLocations();
    loadAlerts();
    loadDashboardCards();
    initializeChat();
});


// HELPER: normalize backend responses
function extractArray(result) {

    if (Array.isArray(result)) return result;

    if (Array.isArray(result.data)) return result.data;

    if (Array.isArray(result.content)) return result.content;

    if (Array.isArray(result.items)) return result.items;

    console.error("Response is not an array:", result);
    return [];
}



// WEATHER DATA
async function loadWeather() {

    const container = document.getElementById("weather-content");
    container.innerHTML = "Loading weather data...";

    try {

        const response = await fetch(WEATHER_API);

        if (!response.ok) {
            throw new Error("Weather API failed");
        }

        const data = await response.json();

        container.innerHTML = `
        <div><strong>City:</strong> ${data.name}</div>
        <div><strong>Temperature:</strong> ${data.main.temp} °C</div>
        <div><strong>Weather:</strong> ${data.weather[0].main}</div>
        <div><strong>Humidity:</strong> ${data.main.humidity}%</div>
        <div><strong>Wind:</strong> ${data.wind.speed} m/s</div>
        `;

    } catch (error) {

        container.innerHTML = "Weather data unavailable";
        console.error("Weather error:", error);

    }
}



// DASHBOARD DATA
async function loadDashboardCards() {

    try {

        const [
            alertsRes,
            zonesRes,
            victimsRes,
            eventsRes,
            damageRes
        ] = await Promise.all([
            fetch(`${BACKEND_API_BASE}/alerts`),
            fetch(`${BACKEND_API_BASE}/disaster-zones`),
            fetch(`${BACKEND_API_BASE}/victim-requests`),
            fetch(`${BACKEND_API_BASE}/disaster-events`),
            fetch(`${BACKEND_API_BASE}/damage-reports`)
        ]);

        window.alerts = extractArray(await alertsRes.json());
        window.disasterZones = extractArray(await zonesRes.json());
        window.victimRequests = extractArray(await victimsRes.json());
        window.disasterEvents = extractArray(await eventsRes.json());
        window.damageReports = extractArray(await damageRes.json());

        console.log("Dashboard data loaded");

    } catch (error) {

        console.error("Dashboard loading error:", error);

    }

}



// DISASTER LOCATIONS
async function loadDisasterLocations() {

    const list = document.getElementById("disaster-locations-list");

    if (!list) return;

    list.innerHTML = "<li>Loading disaster locations...</li>";

    try {

        const response = await fetch(`${BACKEND_API_BASE}/disaster-zones`);

        const result = await response.json();

        const zones = extractArray(result);

        window.disasterZones = zones;

        if (zones.length === 0) {

            list.innerHTML = "<li>No active disaster zones</li>";
            return;

        }

        list.innerHTML = zones.map(zone => `

            <li>
                <i class="fas fa-location-dot"
                style="color:${getSeverityColor(zone.severity || zone.riskLevel)}"></i>

                <strong>${zone.name || zone.zoneName}</strong>

            </li>

        `).join("");

        if (map) loadDisasterMarkers(zones);

    } catch (error) {

        list.innerHTML = "<li>Failed to load locations</li>";
        console.error("Location error:", error);

    }

}



// ALERTS
async function loadAlerts() {

    const list = document.getElementById("alerts-list");

    if (!list) return;

    list.innerHTML = "<li>Loading alerts...</li>";

    try {

        const response = await fetch(`${BACKEND_API_BASE}/alerts`);

        const result = await response.json();

        const alerts = extractArray(result);

        window.alerts = alerts;

        if (alerts.length === 0) {

            list.innerHTML = "<li>No alerts</li>";
            return;

        }

        list.innerHTML = alerts.map(alert => `

            <li>

                <i class="fas fa-bell"
                style="color:${getSeverityColor(alert.severity || alert.alertLevel)}"></i>

                <strong>${alert.title || alert.alertType}</strong>

                <p>${alert.message || alert.description || ""}</p>

            </li>

        `).join("");

    } catch (error) {

        list.innerHTML = "<li>Failed to load alerts</li>";
        console.error("Alerts error:", error);

    }

}



// GOOGLE MAP
let map;

function initMap() {

    const defaultLocation = { lat: 6.0535, lng: 80.2210 }; // Galle

    map = new google.maps.Map(document.getElementById("map-placeholder"), {
        zoom: 7,
        center: defaultLocation,
        mapTypeId: "hybrid"
    });

    loadDisasterLocations();

}



// MAP MARKERS
function loadDisasterMarkers(zones) {

    if (!map || !zones) return;

    zones.forEach(zone => {

        const lat = zone.latitude || zone.lat;
        const lng = zone.longitude || zone.lng;

        if (!lat || !lng) return;

        const marker = new google.maps.Marker({

            position: { lat: parseFloat(lat), lng: parseFloat(lng) },

            map: map,

            icon: {
                path: google.maps.SymbolPath.CIRCLE,
                scale: 10,
                fillColor: getSeverityColor(zone.severity || zone.riskLevel),
                fillOpacity: 0.9,
                strokeColor: "#fff",
                strokeWeight: 2
            },

            title: zone.name || zone.zoneName || "Disaster Zone"

        });


        const infoWindow = new google.maps.InfoWindow({

            content: `
            <div>
                <strong>${zone.name || zone.zoneName}</strong><br>
                Type: ${zone.type || zone.disasterType}<br>
                Severity: ${zone.severity || zone.riskLevel}
            </div>
            `
        });

        marker.addListener("click", () => {
            infoWindow.open(map, marker);
        });

    });

}



// SEVERITY COLOR
function getSeverityColor(severity) {

    const colors = {

        HIGH: "#ff0000",
        CRITICAL: "#ff0000",

        MEDIUM: "#ff9800",
        MODERATE: "#ff9800",

        LOW: "#4caf50",
        MINOR: "#4caf50"

    };

    return colors[severity?.toUpperCase()] || "#2196f3";

}



// AI CHAT SYSTEM


let chatHistory = [];

function initializeChat() {

    const chatInput = document.getElementById("chat-input");
    const sendBtn = document.getElementById("chat-send-btn");

    if (!chatInput || !sendBtn) return;

    addMessageToChat("assistant", "Hello! I'm your disaster assistant. Ask me about alerts, disaster zones, or victim requests.");

    sendBtn.addEventListener("click", sendMessage);

    chatInput.addEventListener("keypress", (e) => {
        if (e.key === "Enter") sendMessage();
    });
}



async function sendMessage() {

    const chatInput = document.getElementById("chat-input");
    const message = chatInput.value.trim();

    if (!message) return;

    addMessageToChat("user", message);

    chatInput.value = "";

    try {

        const contextData = {
            alerts: window.alerts || [],
            disasterZones: window.disasterZones || [],
            victimRequests: window.victimRequests || [],
            disasterEvents: window.disasterEvents || [],
            damageReports: window.damageReports || []
        };

        const response = await fetch("http://localhost:8080/api/v1/chat/message", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({
                message: message,
                history: chatHistory,
                context: contextData
            })

        });

        if (!response.ok) {
            throw new Error("Chat API failed");
        }

        const data = await response.json();

        addMessageToChat("assistant", data.response);

        chatHistory.push(
            {role:"user",content:message},
            {role:"assistant",content:data.response}
        );

    } catch (error) {

        console.error("Chat error:", error);

        addMessageToChat("assistant","Sorry, I couldn't connect to the AI service.");

    }

}



function addMessageToChat(role, content) {

    const chatMessages = document.getElementById("chat-messages");

    const div = document.createElement("div");

    div.className = `chat-message ${role}`;

    div.innerHTML = `
        <div class="message-content">
            ${content}
        </div>
    `;

    chatMessages.appendChild(div);

    chatMessages.scrollTop = chatMessages.scrollHeight;

}



// QUICK ACTION BUTTONS
document.getElementById("reportDisaster").onclick = () => {
    window.location.href = "/report.html";
};

document.getElementById("requestHelp").onclick = () => {
    window.location.href = "/request.html";
};

document.getElementById("findShelter").onclick = () => {
    window.location.href = "/shelters.html";
};

document.getElementById("donate").onclick = () => {
    window.location.href = "/donate.html";
};

document.getElementById("emergencyGuide").onclick = () => {
    window.location.href = "/guide.html";
};