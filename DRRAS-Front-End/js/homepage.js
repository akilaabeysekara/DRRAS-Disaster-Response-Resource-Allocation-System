const BASE = "http://localhost:8080/api/v1";

document.addEventListener("DOMContentLoaded", () => {
    renderNavbar();
});






// pages
// function renderNavbar() {
//     const nav = document.getElementById("nav-menu");
//
//     // 🔒 Safety check
//     if (!nav) {
//         console.error("nav-menu not found in HTML");
//         return;
//     }
//
//     const token = localStorage.getItem("token");
//     let role = localStorage.getItem("role");
//
//     // 🔥 Normalize role (handles ROLE_ADMIN, admin, etc.)
//     if (role) {
//         role = role.toUpperCase().replace("ROLE_", "");
//     }
//
//     console.log("TOKEN:", token);
//     console.log("ROLE:", role);
//
//     let menu = "";
//
//     // ✅ PUBLIC (no login)
//     if (!token) {
//         menu = `
//             <li><a href="/index.html">Dashboard</a></li>
//             <li><a href="/pages/victim-request-page.html">Victim Request</a></li>
//             <li><a href="/pages/donation.html">Donations</a></li>
//         `;
//     }
//
//     // ✅ ADMIN
//     else if (role === "ADMIN") {
//         menu = `
//             <li><a href="/index.html">Dashboard</a></li>
//             <li><a href="/pages/victim-request-page.html">Victim Request</a></li>
//             <li><a href="/pages/resource.html">Resources</a></li>
//             <li><a href="/pages/donation.html">Donations</a></li>
//             <li><a href="/pages/analytics.html">Analytics</a></li>
//         `;
//     }
//
//     // ✅ DONOR
//     else if (role === "DONOR") {
//         menu = `
//             <li><a href="/index.html">Dashboard</a></li>
//             <li><a href="/pages/victim-request-page.html">Victim Request</a></li>
//             <li><a href="/pages/donation.html">Donations</a></li>
//         `;
//     }
//
//     // ✅ FALLBACK (logged but unknown role)
//     else {
//         menu = `
//             <li><a href="/index.html">Dashboard</a></li>
//             <li><a href="/pages/victim-request-page.html">Victim Request</a></li>
//             <li><a href="/pages/donation.html">Donations</a></li>
//         `;
//     }
//
//     nav.innerHTML = menu;
// }





// Weather API
const WEATHER_API =
    "https://api.openweathermap.org/data/2.5/weather?q=Galle&appid=a8ff4af4c59fc6ea6deb429866250059&units=metric";


// INITIALIZE PAGE
document.addEventListener("DOMContentLoaded", () => {
    loadAlerts();
    loadZones();
    loadVictimRequests();
    loadWeather();
    // initializeChat();
});

// WEATHER
async function loadWeather() {
    const el = document.getElementById("weather-content");

    try {
        const res = await fetch("https://api.openweathermap.org/data/2.5/weather?q=Galle&appid=a8ff4af4c59fc6ea6deb429866250059&units=metric");
        const d = await res.json();

        el.innerHTML = `
            <div>${d.name}</div>
            <div>${d.main.temp} °C</div>
            <div>${d.weather[0].main}</div>
        `;
    } catch {
        el.innerHTML = "Weather unavailable";
    }
}

// ALERTS
async function loadAlerts() {
    const list = document.getElementById("alerts");

    try {
        const res = await fetch(`${BASE}/alerts`);
        const data = extractData(await res.json());

        list.innerHTML = data.map(a => `
            <li>
                <strong>${a.title}</strong>
                <p>${a.message}</p>
                <span style="color:${getColor(a.severity)}">${a.severity}</span>
            </li>
        `).join("");

    } catch {
        list.innerHTML = "<li>Error loading alerts</li>";
    }
}

// DISASTER ZONES
async function loadZones() {
    const list = document.getElementById("disaster-zones");

    try {
        const res = await fetch(`${BASE}/disaster-zones`);
        const data = extractData(await res.json());

        list.innerHTML = data.map(z => `
            <li>
                ${z.zoneName}
            </li>
        `).join("");

    } catch {
        list.innerHTML = "<li>Error loading zones</li>";
    }
}

// VICTIM REQUESTS → show in updates
async function loadVictimRequests() {
    const list = document.getElementById("victim-requests");

    try {
        const res = await fetch(`${BASE}/victim-requests`);
        const data = extractData(await res.json());

        list.innerHTML = data.map(v => `
            <li>
                <strong>${v.emergencyType}</strong>
                <p>${v.description}</p>
                <span>${v.priorityLevel}</span>
            </li>
        `).join("");

    } catch {
        list.innerHTML = "<li>Error loading requests</li>";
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



// logout
document.addEventListener("DOMContentLoaded", () => {

    const userIcon = document.getElementById("userIcon");
    const icon = document.querySelector(".user-icon i");

    // SAFETY CHECK
    if (!userIcon) {
        console.log("User icon not found");
        return;
    }

    // COLOR
    if (localStorage.getItem("token")) {
        icon.style.color = "limegreen";
    } else {
        icon.style.color = "white";
    }

    // CLICK
    userIcon.addEventListener("click", () => {

        const token = localStorage.getItem("token");

        if (!token) {
            window.location.href = "./pages/login.html";
        } else {
            const confirmLogout = confirm("Do you want to logout?");

            console.log("CLICKED"); // debug

            if (confirmLogout) {
                localStorage.removeItem("token");
                localStorage.removeItem("role");

                window.location.href = "./pages/login.html";
            }
        }
    });

    document.addEventListener("DOMContentLoaded", () => {

        const menuItems = document.querySelectorAll("[data-permission]");

        menuItems.forEach(item => {

            const permission = item.dataset.permission;

            if (!hasPermission(permission)) {
                item.style.display = "none";
            }

        });

    });



});



