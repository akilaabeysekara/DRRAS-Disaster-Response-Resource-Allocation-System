const BASE_URL = "http://localhost:8080/api/v1/donations";

// Load data when page loads
document.addEventListener("DOMContentLoaded", () => {
    loadDonations();
});

// ================= FETCH ALL =================
async function loadDonations() {
    try {
        const response = await fetch(BASE_URL);
        const result = await response.json();

        console.log(result);

        if (result.status === 200) {
            renderDonationsTable(result.data);
            updateImpactStats(result.data);
        } else {
            showToast("Failed to load donations", true);
        }

    } catch (error) {
        console.error(error);
        showToast("Server error while fetching donations", true);
    }
}

// ================= RENDER TABLE =================
function renderDonationsTable(donations) {
    const tbody = document.getElementById("donationsTableBody");

    if (!donations || donations.length === 0) {
        tbody.innerHTML = `<tr><td colspan="5" style="text-align:center;">No donations found</td></tr>`;
        return;
    }

    tbody.innerHTML = donations.map(d => `
        <tr>
            <td>${d.donorId || "-"}</td>
            <td>${d.type}</td>
            <td>${getDetailsText(d)}</td>
            <td>${new Date().toLocaleString()}</td>
            <td style="color:#10b981;">Received</td>
        </tr>
    `).join("");
}

// ================= DETAILS =================
function getDetailsText(d) {
    if (d.type === "MONEY") return "Monetary Donation";
    if (d.type === "GOODS") return "Material Goods";
    return d.type;
}

// ================= STATS =================
function updateImpactStats(donations) {
    let total = donations.length;
    let money = 0;
    let material = 0;

    donations.forEach(d => {
        if (d.type === "MONEY") money += 1;
        if (d.type === "GOODS") material += 1;
    });

    document.getElementById("totalDonationsCount").innerText = total;
    document.getElementById("totalMonetary").innerText = money;
    document.getElementById("totalMaterialItems").innerText = material;
    document.getElementById("totalMeals").innerText = total * 100;
}

// ================= TOAST =================
function showToast(message, isError = false) {
    const toast = document.createElement("div");
    toast.className = "toast-msg";
    toast.style.background = isError ? "#dc2626" : "#10b981";
    toast.innerText = message;

    document.body.appendChild(toast);
    setTimeout(() => toast.remove(), 3000);
}