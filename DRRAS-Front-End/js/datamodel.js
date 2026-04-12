// ======================== DATA MODELS ========================
// Weather simulation
function updateWeather() {
    const conditions = ['🌧️ Heavy Rain', '⛈️ Thunderstorms', '☁️ Overcast', '🌊 Flood Risk', '💨 Gale Winds'];
    const temp = (24 + Math.random() * 5).toFixed(1);
    const humidity = (75 + Math.random() * 20).toFixed(0);
    const condition = conditions[Math.floor(Math.random() * conditions.length)];
    const wind = (12 + Math.random() * 15).toFixed(1);
    document.getElementById('weather-content').innerHTML = `
            <div class="metric-row"><span class="metric-label">📍 Condition</span><span class="metric-value">${condition}</span></div>
            <div class="metric-row"><span class="metric-label">🌡️ Temperature</span><span class="metric-value">${temp}°C</span></div>
            <div class="metric-row"><span class="metric-label">💧 Humidity</span><span class="metric-value">${humidity}%</span></div>
            <div class="metric-row"><span class="metric-label">💨 Wind Speed</span><span class="metric-value">${wind} km/h</span></div>
            <div class="stat-grid"><div class="stat-item"><div class="stat-number">⚠️ HIGH</div><div class="stat-desc">Flood Alert Level</div></div>
            <div class="stat-item"><div class="stat-number">7.2k</div><div class="stat-desc">Affected</div></div></div>
        `;
}
setInterval(updateWeather, 18000);
updateWeather();

// Disaster locations
const locations = [
    { name: "Kalutara North", severity: "high", desc: "Severe flooding" },
    { name: "Matugama", severity: "high", desc: "River overflow" },
    { name: "Panadura", severity: "medium", desc: "Urban inundation" },
    { name: "Agalawatta", severity: "medium", desc: "Landslide risk" },
    { name: "Beruwala", severity: "low", desc: "Waterlogging" }
];
function renderLocations() {
    const list = document.getElementById('disaster-locations-list');
    list.innerHTML = locations.map(loc => `<li><i class="fas fa-map-pin"></i><span><strong>${loc.name}</strong> - ${loc.desc} </span><span class="item-time ${loc.severity === 'high' ? 'sev-high' : (loc.severity === 'medium' ? 'sev-med' : 'sev-low')}">● ${loc.severity}</span></li>`).join('');
}
renderLocations();

// Alerts & rescue updates
let alerts = [
    { text: "Flash flood warning: Kalutara region until 8pm", time: "12:34 PM", severity: "high" },
    { text: "Evacuation center opened at Kalutara Maha Vidyalaya", time: "11:20 AM", severity: "medium" },
    { text: "Road closure: Galle road near Katukurunda", time: "10:05 AM", severity: "high" }
];
let rescueUpdates = [
    { text: "Navy deployed 4 boats in flood zones", time: "09:45 AM" },
    { text: "2000 meals distributed in camps", time: "11:10 AM" },
    { text: "Medical camp active at Nagoda hospital", time: "12:00 PM" }
];
function renderAlerts() {
    const container = document.getElementById('alerts-list');
    container.innerHTML = alerts.map(a => `<li><i class="fas fa-bell"></i><span>${a.text}</span><span class="item-time ${a.severity === 'high' ? 'sev-high' : 'sev-med'}">${a.time}</span></li>`).join('');
}
function renderRescue() {
    const container = document.getElementById('rescue-updates-list');
    container.innerHTML = rescueUpdates.map(u => `<li><i class="fas fa-truck-medical"></i><span>${u.text}</span><span class="item-time">${u.time}</span></li>`).join('');
}
renderAlerts(); renderRescue();

// quick actions toasts
const btns = ['reportDisaster','requestHelp','findShelter','donate','emergencyGuide'];
btns.forEach(id => {
    document.getElementById(id).addEventListener('click', () => {
        alert(`✅ Action: ${id.replace(/([A-Z])/g, ' $1').trim()} | Dispatch team notified.`);
    });
});

// ======================== BOT CHAT LOGIC (POPUP, SCROLLABLE) ========================
const chatWindow = document.getElementById('chatWindow');
const openChatBtn = document.getElementById('openChatBtn');
const closeChatBtn = document.getElementById('closeChatBtn');

openChatBtn.addEventListener('click', () => {
    chatWindow.classList.remove('hidden');
});
closeChatBtn.addEventListener('click', () => {
    chatWindow.classList.add('hidden');
});

// Message store
let botMessages = [
    { text: "🤖 Hello! I'm DRRAS Assistant. Ask me about shelters, first aid, evacuation routes, food distribution, or flood safety.", sender: "bot", timestamp: new Date().toLocaleTimeString([], {hour:'2-digit', minute:'2-digit'}) }
];

const botArea = document.getElementById('botMessagesArea');

function renderBotMessages() {
    botArea.innerHTML = botMessages.map(msg => `
            <div class="message-bubble ${msg.sender === 'bot' ? 'bot-msg' : 'user-msg'}">
                ${msg.text}
                <span class="msg-time">${msg.timestamp}</span>
            </div>
        `).join('');
    botArea.scrollTop = botArea.scrollHeight;
}

// Smart bot reply engine with disaster-specific knowledge
function botReply(input) {
    const q = input.toLowerCase();

    // Shelter & Evacuation
    if (q.includes('shelter') || q.includes('evacuation') || q.includes('where to go')) {
        return "🏠 <strong>Evacuation Shelters:</strong><br>• Kalutara Central College (main hall)<br>• Aluthgama Community Hall<br>• Panadura Indoor Stadium<br>• Mathugama Town Hall<br>📍 Transportation available from collection points.";
    }
    // Flood safety
    if (q.includes('flood') || q.includes('water rising') || q.includes('flooded')) {
        return "⚠️ <strong>Flood Safety:</strong><br>• Move to higher ground immediately<br>• Avoid walking/driving through floodwater<br>• Turn off electricity if water enters<br>• Emergency hotline: 117 or 112<br>• Rescue boats active in Kalutara, Matugama.";
    }
    // First aid / medical
    if (q.includes('first aid') || q.includes('medical') || q.includes('injury') || q.includes('doctor')) {
        return "🩹 <strong>Medical Assistance:</strong><br>• Apply pressure to bleeding wounds<br>• Keep sterile bandages<br>• Medical camps: Nagoda Base Hospital, Beruwala Clinic<br>• Mobile clinics near evacuation centers.<br>• For emergencies dial 1990.";
    }
    // Food & water
    if (q.includes('food') || q.includes('water') || q.includes('hungry') || q.includes('drinking')) {
        return "🍲 <strong>Food & Water Distribution:</strong><br>• Kalutara Main Mosque - meals & water<br>• Katukurunda School - 24/7 supply<br>• Mathugama Stadium - dry rations<br>• Potable water tankers deployed across affected zones.";
    }
    // Rescue / Help request
    if (q.includes('help') || q.includes('rescue') || q.includes('stuck') || q.includes('trapped')) {
        return "🆘 <strong>Rescue Coordination:</strong><br>• Call 112 for immediate rescue<br>• Use 'Request Help' button on dashboard<br>• Navy & Army teams deployed in flood zones<br>• Share your exact location for priority assistance.";
    }
    // Road closures / transport
    if (q.includes('road') || q.includes('closed') || q.includes('travel')) {
        return "🚧 <strong>Road Status:</strong><br>• Galle road near Katukurunda - closed<br>• Kalutara bridge - accessible only for emergency vehicles<br>• Alternative route via Horana available.<br>• Avoid unnecessary travel.";
    }
    // Donation related
    if (q.includes('donate') || q.includes('donation') || q.includes('contribute')) {
        return "❤️ <strong>Donation Channels:</strong><br>• Click 'Donate' button on dashboard<br>• Bank: DRRAS Relief Fund (Account 009876)<br>• Essential items accepted at collection centers.";
    }
    // General greeting
    if (q.includes('hello') || q.includes('hi') || q.includes('hey')) {
        return "👋 Hello! I'm here to assist with disaster response info. Ask me about shelters, flood safety, medical aid, food distribution, or rescue updates.";
    }

    return "📢 I'm your DRRAS Assistant. You can ask about: <strong>shelters, flood safety, first aid, food/water, rescue, road closures, donations</strong>. How can I help you today?";
}

function addMessage(text, isUser = false) {
    const time = new Date().toLocaleTimeString([], {hour:'2-digit', minute:'2-digit'});
    if (isUser) {
        botMessages.push({ text: text, sender: "user", timestamp: time });
    } else {
        botMessages.push({ text: text, sender: "bot", timestamp: time });
    }
    renderBotMessages();
}

// Send message handler
const chatInput = document.getElementById('chatInput');
const sendBtn = document.getElementById('sendChatBtn');

function handleSendMessage() {
    const msg = chatInput.value.trim();
    if (!msg) return;

    // Add user message
    addMessage(msg, true);
    chatInput.value = '';

    // Get bot reply after short delay (simulate thinking)
    const reply = botReply(msg);
    setTimeout(() => {
        addMessage(reply, false);
    }, 300);
}

sendBtn.addEventListener('click', handleSendMessage);
chatInput.addEventListener('keypress', (e) => {
    if (e.key === 'Enter') {
        e.preventDefault();
        handleSendMessage();
    }
});

// Initial render
renderBotMessages();

// Auto-refresh alerts & rescue updates every 20 seconds
setInterval(() => {
    const newAlert = {
        text: `🚨 ${Math.random() > 0.5 ? 'Evacuation extended to Payagala area' : 'High tide alert: 3PM today'}`,
        time: new Date().toLocaleTimeString([], {hour:'2-digit', minute:'2-digit'}),
        severity: "high"
    };
    alerts.unshift(newAlert);
    if(alerts.length > 5) alerts.pop();
    renderAlerts();

    const newRescue = {
        text: `🆘 Rescue team deployed to ${Math.random() > 0.6 ? 'Katukurunda zone' : 'Waskaduwa coastal belt'}`,
        time: new Date().toLocaleTimeString([], {hour:'2-digit', minute:'2-digit'})
    };
    rescueUpdates.unshift(newRescue);
    if(rescueUpdates.length > 5) rescueUpdates.pop();
    renderRescue();

    // Also update locations severity (visual)
    if (Math.random() > 0.7) {
        const randomLoc = locations[Math.floor(Math.random() * locations.length)];
        if (randomLoc.severity !== 'high') {
            randomLoc.severity = Math.random() > 0.6 ? 'high' : 'medium';
            renderLocations();
        }
    }
}, 22000);

// Optional: Show system alert in chat occasionally (proactive)
setInterval(() => {
    if (!chatWindow.classList.contains('hidden') && Math.random() > 0.75) {
        const proactiveMsg = "📢 SYSTEM: New flood warning issued for low-lying areas. Seek shelter immediately if in Kalutara South.";
        botMessages.push({ text: proactiveMsg, sender: "bot", timestamp: new Date().toLocaleTimeString([], {hour:'2-digit', minute:'2-digit'}) });
        renderBotMessages();
    }
}, 45000);

console.log("Disaster Response System Active | Chat Popup with AI Assistant (Scrollable)");