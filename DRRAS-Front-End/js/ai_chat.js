const BASE_URL = "http://localhost:8080/api/v1";

//Send message
async function sendMessage() {

    const input = document.getElementById("userInput");
    const message = input.value.trim().toLowerCase();

    if (message === "") return;

    addMessage(message, "user");
    input.value = "";

    //Intent handling
    if (message.includes("shelter")) {
        getShelters();
    }
    else if (message.includes("inventory")) {
        getInventory();
    }
    else if (message.includes("aid")) {
        getAidPackages();
    }
    else {
        addMessage("Sorry, I don't understand. Try 'show shelters' or 'inventory'", "bot");
    }
}

//================ API CALLS =================

//Shelters
async function getShelters() {
    try {
        const res = await fetch(`${BASE_URL}/shelters`);
        const data = await res.json();

        let reply = "🏠 Available Shelters:\n";

        data.forEach(s => {
            reply += `\n• ${s.name} (Capacity: ${s.capacity})`;
        });

        addMessage(reply, "bot");

    } catch (err) {
        addMessage("Error loading shelters", "bot");
    }
}

//Inventory
async function getInventory() {
    try {
        const res = await fetch(`${BASE_URL}/inventory`);
        const data = await res.json();

        let reply = "📦 Inventory Items:\n";

        data.forEach(i => {
            reply += `\n• ${i.name} (Qty: ${i.quantity})`;
        });

        addMessage(reply, "bot");

    } catch (err) {
        addMessage("Error loading inventory", "bot");
    }
}

//Aid Packages
async function getAidPackages() {
    try {
        const res = await fetch(`${BASE_URL}/aid-packages`);
        const data = await res.json();

        let reply = "🎁 Aid Packages:\n";

        data.forEach(a => {
            reply += `\n• ${a.name} (Qty: ${a.quantity})`;
        });

        addMessage(reply, "bot");

    } catch (err) {
        addMessage("Error loading aid packages", "bot");
    }
}

//================ UI =================

//Add message
function addMessage(text, sender) {

    const chatBox = document.getElementById("chatBox");

    const msgDiv = document.createElement("div");
    msgDiv.classList.add("message", sender);

    msgDiv.innerText = text;

    chatBox.appendChild(msgDiv);
    chatBox.scrollTop = chatBox.scrollHeight;
}

//Enter key
document.getElementById("userInput").addEventListener("keypress", function (e) {
    if (e.key === "Enter") {
        sendMessage();
    }
});