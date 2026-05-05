document.addEventListener("DOMContentLoaded", () => {

    // ================= BASE CONFIG =================
    const API_BASE = "http://localhost:8080/api/v1/victim-requests";
    let victimRequests = [];

// ================= UTIL =================
    function getHeaders() {
        return {
            "Content-Type": "application/json"
        };
    }

    function showToast(message, isError = false) {
        const toast = document.createElement('div');
        toast.className = 'toast-msg';
        toast.style.background = isError ? '#dc2626' : '#10b981';
        toast.innerText = message;
        document.body.appendChild(toast);
        setTimeout(() => toast.remove(), 3000);
    }

// ================= GET ALL =================
    async function fetchVictimRequests() {
        try {
            const response = await fetch(API_BASE, {
                method: "GET",
                headers: getHeaders()
            });

            const result = await response.json();

            if (result.status === 200) {
                victimRequests = result.data;
                renderRequestsTable();
            } else {
                showToast("Failed to fetch data", true);
            }

        } catch (err) {
            console.error(err);
            showToast("Server error", true);
        }
    }

// ================= CREATE =================
    async function createVictimRequest(data) {
        try {
            const response = await fetch(API_BASE, {
                method: "POST",
                headers: getHeaders(),
                body: JSON.stringify(data)
            });

            const result = await response.json();

            if (result.status === 201 || result.status === 200) {
                showToast("Request created successfully");
                fetchVictimRequests();
            } else {
                showToast(result.message || "Create failed", true);
            }

        } catch (err) {
            console.error(err);
            showToast("Server error", true);
        }
    }

// ================= UPDATE =================
    async function updateVictimRequest(id, data) {
        try {
            const response = await fetch(`${API_BASE}/${id}`, {
                method: "PUT",
                headers: getHeaders(),
                body: JSON.stringify(data)
            });

            const result = await response.json();

            if (result.status === 200) {
                showToast("Request updated");
                fetchVictimRequests();
            } else {
                showToast("Update failed", true);
            }

        } catch (err) {
            console.error(err);
            showToast("Server error", true);
        }
    }

// ================= DELETE =================
    async function deleteVictimRequest(id) {
        if (!confirm("Are you sure to delete this request?")) return;

        try {
            const response = await fetch(`${API_BASE}/${id}`, {
                method: "DELETE",
                headers: getHeaders()
            });

            const result = await response.json();

            if (result.status === 200) {
                showToast("Deleted successfully");
                fetchVictimRequests();
            } else {
                showToast("Delete failed", true);
            }

        } catch (err) {
            console.error(err);
            showToast("Server error", true);
        }
    }

// ================= RENDER =================
    function getPriorityClass(priority) {
        if (priority === "CRITICAL") return "status-pending";
        if (priority === "HIGH") return "status-pending";
        if (priority === "MEDIUM") return "status-approved";
        return "status-rescued";
    }

    function getStatusClass(status) {
        if (status === "PENDING") return "status-pending";
        if (status === "APPROVED") return "status-approved";
        return "status-rescued";
    }

    function renderRequestsTable() {
        const tbody = document.getElementById('requestsTableBody');

        if (!victimRequests || victimRequests.length === 0) {
            tbody.innerHTML = `<tr><td colspan="9">No Data</td></tr>`;
            return;
        }

        tbody.innerHTML = victimRequests.map(req => `
        <tr>
            <td>${req.id}</td>
            <td>${req.emergencyType}</td>
            <td>${req.assistanceType}</td>
            <td>${req.numberOfPeople}</td>
            <td>${req.contactName}</td>
            <td>${req.contactNumber}</td>
            <td><span class="${getPriorityClass(req.priorityLevel)}">${req.priorityLevel}</span></td>
            <td><span class="${getStatusClass(req.status)}">${req.status}</span></td>
            <td>
                <button onclick="editRequest('${req.id}')">Edit</button>
                <button onclick="deleteVictimRequest('${req.id}')">Delete</button>
            </td>
        </tr>
    `).join('');
    }

// ================= FORM =================
    document.getElementById("victimRequestForm").addEventListener("submit", function (e) {
        e.preventDefault();

        const data = {
            emergencyType: document.getElementById("emergencyType").value,
            assistanceType: document.getElementById("assistanceType").value,
            description: document.getElementById("description").value,
            numberOfPeople: parseInt(document.getElementById("numberOfPeople").value),
            condition: document.getElementById("condition").value,
            contactName: document.getElementById("contactName").value,
            contactNumber: document.getElementById("contactNumber").value,
            priorityLevel: document.getElementById("priorityLevel").value,
            disasterEventId: document.getElementById("disasterEventId").value,
            locationId: document.getElementById("locationId").value
        };

        const editingId = this.getAttribute("data-edit-id");

        if (editingId) {
            updateVictimRequest(editingId, data);
            this.removeAttribute("data-edit-id");
        } else {
            createVictimRequest(data);
        }

        this.reset();
    });

// ================= EDIT =================
    function editRequest(id) {
        const req = victimRequests.find(r => r.id === id);
        if (!req) return;

        document.getElementById("emergencyType").value = req.emergencyType;
        document.getElementById("assistanceType").value = req.assistanceType;
        document.getElementById("description").value = req.description;
        document.getElementById("numberOfPeople").value = req.numberOfPeople;
        document.getElementById("condition").value = req.condition;
        document.getElementById("contactName").value = req.contactName;
        document.getElementById("contactNumber").value = req.contactNumber;
        document.getElementById("priorityLevel").value = req.priorityLevel;
        document.getElementById("disasterEventId").value = req.disasterEventId;
        document.getElementById("locationId").value = req.locationId;

        document.getElementById("victimRequestForm").setAttribute("data-edit-id", id);
    }

// ================= INIT =================
    fetchVictimRequests();

// OPTIONAL AUTO REFRESH
    setInterval(fetchVictimRequests, 10000);

});
