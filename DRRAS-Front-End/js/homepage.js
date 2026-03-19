
// Weather API
const WEATHER_API =
    "https://api.openweathermap.org/data/2.5/weather?q=Galle&appid=a8ff4af4c59fc6ea6deb429866250059&units=metric";


// INITIALIZE PAGE

document.addEventListener("DOMContentLoaded", () => {
    loadWeather();
    // loadStats();
    // loadVictimRequests();
    // loadDisasterLocations();
    // loadAlerts();
    // loadRescueUpdates();
});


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

        container.innerHTML = "⚠ Weather data unavailable";

        console.error("Weather error:", error);
    }
}


// DISASTER STATISTICS


// VICTIM REQUESTS


// DISASTER LOCATIONS


// ALERTS


// RESCUE UPDATES


// GOOGLE MAP

let map;

function initMap() {

    const defaultLocation = { lat: 6.0535, lng: 80.2210 }; // Galle

    map = new google.maps.Map(document.getElementById("map-placeholder"), {
        zoom: 6,
        center: defaultLocation,
    });

   // loadDisasterMarkers();
}



// MAP MARKERS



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