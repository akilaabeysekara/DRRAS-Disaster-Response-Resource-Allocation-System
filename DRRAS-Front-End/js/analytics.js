// Mock analytics data
let emergencyStats = {
    labels: ["Flood", "Earthquake", "Cyclone", "Landslide", "Fire"],
    data: [48, 12, 18, 14, 8]
};

let resourceStats = {
    labels: ["Medical", "Food", "Shelter", "Transport", "Equipment"],
    data: [35, 28, 22, 10, 15]
};

let severityStats = {
    labels: ["Critical", "High", "Medium", "Low"],
    data: [22, 31, 28, 19]
};

let weeklyTrend = {
    labels: ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"],
    data: [42, 58, 73, 89, 104, 97, 112]
};

// Recent requests for table
let recentRequests = [
    { id: "REQ-1024", type: "Flood", assistance: "Rescue", priority: "Critical", status: "Resolved", responseTime: "12 min", location: "Kalutara North" },
    { id: "REQ-1025", type: "Flood", assistance: "Medical", priority: "High", status: "Resolved", responseTime: "18 min", location: "Matugama" },
    { id: "REQ-1026", type: "Cyclone", assistance: "Shelter", priority: "High", status: "In Progress", responseTime: "24 min", location: "Panadura" },
    { id: "REQ-1027", type: "Landslide", assistance: "Rescue", priority: "Critical", status: "Resolved", responseTime: "9 min", location: "Agalawatta" },
    { id: "REQ-1028", type: "Flood", assistance: "Food/Water", priority: "Medium", status: "Resolved", responseTime: "35 min", location: "Beruwala" },
    { id: "REQ-1029", type: "Earthquake", assistance: "Medical", priority: "Critical", status: "In Progress", responseTime: "15 min", location: "Kalutara South" },
    { id: "REQ-1030", type: "Fire", assistance: "Shelter", priority: "High", status: "Pending", responseTime: "--", location: "Waskaduwa" }
];

// Chart instances
let emergencyChart, resourceChart, severityChart, trendChart;

function initCharts() {
    const ctx1 = document.getElementById('emergencyChart').getContext('2d');
    const ctx2 = document.getElementById('resourceChart').getContext('2d');
    const ctx3 = document.getElementById('severityChart').getContext('2d');
    const ctx4 = document.getElementById('trendChart').getContext('2d');

    emergencyChart = new Chart(ctx1, {
        type: 'doughnut',
        data: {
            labels: emergencyStats.labels,
            datasets: [{
                data: emergencyStats.data,
                backgroundColor: ['#3b82f6', '#f59e0b', '#ec489a', '#10b981', '#ef4444'],
                borderWidth: 0
            }]
        },
        options: { responsive: true, maintainAspectRatio: true, plugins: { legend: { position: 'bottom', labels: { color: '#cbd5e1' } } } }
    });

    resourceChart = new Chart(ctx2, {
        type: 'bar',
        data: {
            labels: resourceStats.labels,
            datasets: [{
                label: 'Allocation %',
                data: resourceStats.data,
                backgroundColor: '#60a5fa',
                borderRadius: 8
            }]
        },
        options: { responsive: true, maintainAspectRatio: true, scales: { y: { beginAtZero: true, max: 50, grid: { color: '#334155' }, ticks: { color: '#cbd5e1' } }, x: { ticks: { color: '#cbd5e1' } } }, plugins: { legend: { labels: { color: '#cbd5e1' } } } }
    });

    severityChart = new Chart(ctx3, {
        type: 'pie',
        data: {
            labels: severityStats.labels,
            datasets: [{
                data: severityStats.data,
                backgroundColor: ['#ef4444', '#f97316', '#eab308', '#22c55e'],
                borderWidth: 0
            }]
        },
        options: { responsive: true, maintainAspectRatio: true, plugins: { legend: { position: 'bottom', labels: { color: '#cbd5e1' } } } }
    });

    trendChart = new Chart(ctx4, {
        type: 'line',
        data: {
            labels: weeklyTrend.labels,
            datasets: [{
                label: 'Requests Received',
                data: weeklyTrend.data,
                borderColor: '#facc15',
                backgroundColor: 'rgba(250, 204, 21, 0.1)',
                fill: true,
                tension: 0.3,
                pointBackgroundColor: '#facc15'
            }]
        },
        options: { responsive: true, maintainAspectRatio: true, scales: { y: { beginAtZero: true, grid: { color: '#334155' }, ticks: { color: '#cbd5e1' } }, x: { ticks: { color: '#cbd5e1' } } }, plugins: { legend: { labels: { color: '#cbd5e1' } } } }
    });
}

function updateKPIs() {
    // Simulate dynamic KPI updates
    const totalVictims = 12480 + Math.floor(Math.random() * 200);
    const resolved = 847 + Math.floor(Math.random() * 15);
    const deployed = 2345 + Math.floor(Math.random() * 50);
    const avgResp = 24 - Math.floor(Math.random() * 3);

    document.getElementById('totalVictims').innerText = totalVictims.toLocaleString();
    document.getElementById('resolvedRequests').innerText = resolved;
    document.getElementById('resourcesDeployed').innerText = deployed.toLocaleString();
    document.getElementById('avgResponse').innerHTML = avgResp + '<span style="font-size:1rem;">min</span>';
}

function renderAnalyticsTable() {
    const tbody = document.getElementById('analyticsTableBody');
    tbody.innerHTML = recentRequests.map(req => {
        let priorityClass = req.priority === "Critical" ? "severity-high" : (req.priority === "High" ? "severity-med" : "severity-low");
        let statusColor = req.status === "Resolved" ? "#4ade80" : (req.status === "In Progress" ? "#facc15" : "#f87171");
        return `
                <tr>
                    <td><strong>${req.id}</strong></td>
                    <td>${req.type}</td>
                    <td>${req.assistance}</td>
                    <td class="${priorityClass}">${req.priority}</td>
                    <td><span style="color:${statusColor};">●</span> ${req.status}</td>
                    <td>${req.responseTime}</td>
                    <td>${req.location}</td>
                </tr>
            `;
    }).join('');
}

// Simulate real-time data updates every 12 seconds
let interval;
function startRealTimeUpdates() {
    interval = setInterval(() => {
        // Randomly increment some stats
        emergencyStats.data = emergencyStats.data.map(d => d + (Math.random() > 0.7 ? 1 : 0));
        let total = emergencyStats.data.reduce((a,b) => a+b, 0);
        if(total > 150) emergencyStats.data = emergencyStats.data.map(d => Math.max(5, d-2));

        resourceStats.data = resourceStats.data.map(d => d + (Math.random() > 0.8 ? 1 : -1));
        resourceStats.data = resourceStats.data.map(d => Math.max(5, Math.min(45, d)));

        severityStats.data = severityStats.data.map(d => d + (Math.random() > 0.75 ? 1 : 0));
        let sevTotal = severityStats.data.reduce((a,b) => a+b, 0);
        if(sevTotal > 120) severityStats.data = severityStats.data.map(d => Math.max(10, d-1));

        // Update weekly trend
        weeklyTrend.data = weeklyTrend.data.map(d => d + (Math.random() > 0.6 ? Math.floor(Math.random() * 5) - 2 : 0));
        weeklyTrend.data = weeklyTrend.data.map(d => Math.max(30, Math.min(140, d)));

        // Update charts
        emergencyChart.data.datasets[0].data = emergencyStats.data;
        emergencyChart.update();

        resourceChart.data.datasets[0].data = resourceStats.data;
        resourceChart.update();

        severityChart.data.datasets[0].data = severityStats.data;
        severityChart.update();

        trendChart.data.datasets[0].data = weeklyTrend.data;
        trendChart.update();

        updateKPIs();

        // Add a new request to table occasionally
        if(Math.random() > 0.6) {
            const newTypes = ["Flood", "Cyclone", "Landslide", "Earthquake"];
            const newAssist = ["Rescue", "Medical", "Food/Water", "Shelter"];
            const newPriority = ["Critical", "High", "Medium"];
            const newStatus = ["Pending", "In Progress"];
            const newReq = {
                id: `REQ-${Math.floor(Math.random() * 9000 + 2000)}`,
                type: newTypes[Math.floor(Math.random() * newTypes.length)],
                assistance: newAssist[Math.floor(Math.random() * newAssist.length)],
                priority: newPriority[Math.floor(Math.random() * newPriority.length)],
                status: newStatus[Math.floor(Math.random() * newStatus.length)],
                responseTime: Math.floor(Math.random() * 30 + 5) + " min",
                location: ["Kalutara", "Matugama", "Panadura", "Beruwala"][Math.floor(Math.random() * 4)]
            };
            recentRequests.unshift(newReq);
            if(recentRequests.length > 8) recentRequests.pop();
            renderAnalyticsTable();
        }

        // Update some request statuses randomly
        recentRequests.forEach(req => {
            if(req.status === "Pending" && Math.random() > 0.85) {
                req.status = "In Progress";
                req.responseTime = Math.floor(Math.random() * 20 + 10) + " min";
            } else if(req.status === "In Progress" && Math.random() > 0.9) {
                req.status = "Resolved";
            }
        });
        renderAnalyticsTable();

    }, 14000);
}

// Quick actions
const actionIds = ['reportDisaster', 'requestHelp', 'findShelter', 'donate', 'emergencyGuide'];
actionIds.forEach(id => {
    const btn = document.getElementById(id);
    if(btn) {
        btn.addEventListener('click', () => {
            if(id === 'reportDisaster') {
                alert("✅ Disaster report forwarded. Analytics will update with new incident data.");
            } else if(id === 'requestHelp') {
                alert("✅ Help request logged. Check analytics for response time trends.");
            } else if(id === 'findShelter') {
                alert("🏠 Shelter analytics: 78% occupancy in Kalutara shelters. 320 spaces available.");
            } else if(id === 'donate') {
                alert("❤️ Donation analytics show 45% increase in contributions this week. Thank you!");
            } else if(id === 'emergencyGuide') {
                alert("📘 Emergency guide: Analytics show floods are the most frequent (48%). Stay prepared.");
            }
        });
    }
});

// Initial load
initCharts();
updateKPIs();
renderAnalyticsTable();
startRealTimeUpdates();

// Cleanup on page unload (optional)
window.addEventListener('beforeunload', () => {
    if(interval) clearInterval(interval);
});