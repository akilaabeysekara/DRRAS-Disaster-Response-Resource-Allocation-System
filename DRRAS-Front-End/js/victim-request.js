// Mock data store for requests (matching DTO fields)
let victimRequests = [
    {
        id: "REQ-001",
        emergencyType: "FLOOD",
        assistanceType: "RESCUE",
        description: "Family trapped on rooftop, water rising fast",
        numberOfPeople: 4,
        condition: "TRAPPED",
        contactName: "Amara Perera",
        contactPhone: "0771234567",
        priorityLevel: "CRITICAL",
        status: "PENDING",
        disasterEventId: "DIS-FLOOD-KLT-01",
        locationId: "Kalutara North, Temple Road",
        createdAt: new Date(Date.now() - 25 * 60000).toLocaleString()
    },
    {
        id: "REQ-002",
        emergencyType: "LANDSLIDE",
        assistanceType: "MEDICAL",
        description: "Injuries from collapsed wall, need ambulance",
        numberOfPeople: 2,
        condition: "INJURED",
        contactName: "Sunil Rathnayake",
        contactPhone: "0719876543",
        priorityLevel: "HIGH",
        status: "APPROVED",
        disasterEventId: "DIS-LAND-MTG-02",
        locationId: "Matugama, Illukpitiya",
        createdAt: new Date(Date.now() - 2 * 3600000).toLocaleString()
    },
    {
        id: "REQ-003",
        emergencyType: "CYCLONE",
        assistanceType: "SHELTER",
        description: "Roof damaged, need temporary shelter for family",
        numberOfPeople: 5,
        condition: "DISPLACED",
        contactName: "Nimali Jayasinghe",
        contactPhone: "0761122334",
        priorityLevel: "MEDIUM",
        status: "RESCUED",
        disasterEventId: "DIS-CYCLONE-03",
        locationId: "Panadura coastal area",
        createdAt: new Date(Date.now() - 5 * 3600000).toLocaleString()
    }
];

// Helper: map enum values to display
function getEmergencyIcon(type) {
    const map = { FLOOD: "🌊", EARTHQUAKE: "🏔️", CYCLONE: "🌀", LANDSLIDE: "⛰️", FIRE: "🔥", OTHER: "⚠️" };
    return map[type] || "⚠️";
}

function getPriorityClass(priority) {
    if(priority === "CRITICAL") return "status-pending";
    if(priority === "HIGH") return "status-pending";
    if(priority === "MEDIUM") return "status-approved";
    return "status-rescued";
}

function getStatusClass(status) {
    if(status === "PENDING") return "status-pending";
    if(status === "APPROVED") return "status-approved";
    return "status-rescued";
}

function renderRequestsTable() {
    const tbody = document.getElementById('requestsTableBody');
    if(victimRequests.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" style="text-align:center;">No requests yet</td></tr>';
        return;
    }
    tbody.innerHTML = victimRequests.map(req => `
            <tr>
                <td>${getEmergencyIcon(req.emergencyType)} ${req.emergencyType}</td>
                <td>${req.assistanceType.replace('_', ' ')}</td>
                <td>${req.numberOfPeople}</td>
                <td>${req.contactName}</td>
                <td><span class="status-badge ${getPriorityClass(req.priorityLevel)}">${req.priorityLevel}</span></td>
                <td><span class="status-badge ${getStatusClass(req.status)}">${req.status}</span></td>
            </tr>
        `).join('');
}

// Show toast notification
function showToast(message, isError = false) {
    const toast = document.createElement('div');
    toast.className = 'toast-msg';
    toast.style.background = isError ? '#dc2626' : '#10b981';
    toast.innerHTML = `<i class="fas ${isError ? 'fa-exclamation-circle' : 'fa-check-circle'}"></i> ${message}`;
    document.body.appendChild(toast);
    setTimeout(() => toast.remove(), 3200);
}

// Submit handler (matching DTO fields)
document.getElementById('victimRequestForm').addEventListener('submit', function(e) {
    e.preventDefault();

    // Gather values
    const emergencyType = document.getElementById('emergencyType').value;
    const assistanceType = document.getElementById('assistanceType').value;
    const description = document.getElementById('description').value.trim();
    const numberOfPeople = parseInt(document.getElementById('numberOfPeople').value);
    const condition = document.getElementById('condition').value;
    const contactName = document.getElementById('contactName').value.trim();
    const contactPhone = document.getElementById('contactPhone').value.trim();
    const priorityLevel = document.getElementById('priorityLevel').value;
    const disasterEventId = document.getElementById('disasterEventId').value.trim() || "DIS-GEN-001";
    const locationId = document.getElementById('locationId').value.trim();

    // Validations
    if(!emergencyType || !assistanceType || !description || !condition || !contactName || !contactPhone || !priorityLevel || !locationId) {
        showToast("Please fill all required fields", true);
        return;
    }
    if(numberOfPeople < 1) {
        showToast("Number of people must be positive", true);
        return;
    }
    const phoneRegex = /^\+?[0-9]{10}$/;
    if(!phoneRegex.test(contactPhone.replace(/\s/g, ''))) {
        showToast("Invalid phone number format (10 digits, optional +)", true);
        return;
    }
    if(contactName.length > 50) {
        showToast("Contact name too long (max 50)", true);
        return;
    }

    // Create new request object (matching VictimRequestDTO fields)
    const newRequest = {
        id: `REQ-${Math.floor(Math.random() * 9000 + 1000)}`,
        emergencyType: emergencyType,
        assistanceType: assistanceType,
        description: description,
        numberOfPeople: numberOfPeople,
        condition: condition,
        contactName: contactName,
        contactPhone: contactPhone,
        priorityLevel: priorityLevel,
        status: "PENDING",
        disasterEventId: disasterEventId,
        locationId: locationId,
        createdAt: new Date().toLocaleString(),
        severityScore: priorityLevel === "CRITICAL" ? 9.5 : (priorityLevel === "HIGH" ? 7.5 : (priorityLevel === "MEDIUM" ? 5 : 2.5))
    };

    // Add to list
    victimRequests.unshift(newRequest);
    renderRequestsTable();

    // Reset form (except disaster event ID)
    document.getElementById('emergencyType').value = '';
    document.getElementById('assistanceType').value = '';
    document.getElementById('description').value = '';
    document.getElementById('numberOfPeople').value = '1';
    document.getElementById('condition').value = '';
    document.getElementById('contactName').value = '';
    document.getElementById('contactPhone').value = '';
    document.getElementById('priorityLevel').value = '';
    document.getElementById('locationId').value = '';

    showToast(`✅ Request submitted! ID: ${newRequest.id}. Response team notified.`, false);

    // Simulate auto-update after 3 seconds for demo (change status to show progress)
    setTimeout(() => {
        const idx = victimRequests.findIndex(r => r.id === newRequest.id);
        if(idx !== -1 && victimRequests[idx].status === "PENDING") {
            victimRequests[idx].status = "APPROVED";
            renderRequestsTable();
            showToast(`📢 Request ${newRequest.id} has been APPROVED. Rescue team dispatched.`, false);
        }
    }, 4000);
});

// Quick actions (consistent with dashboard)
const actionIds = ['reportDisaster', 'requestHelp', 'findShelter', 'donate', 'emergencyGuide'];
actionIds.forEach(id => {
    const btn = document.getElementById(id);
    if(btn) {
        btn.addEventListener('click', () => {
            if(id === 'requestHelp') {
                window.scrollTo({ top: 0, behavior: 'smooth' });
                showToast("Fill the form above to request help immediately", false);
            } else {
                alert(`✅ ${id.replace(/([A-Z])/g, ' $1').trim()} feature | Disaster response team alerted.`);
            }
        });
    }
});

// Initial render
renderRequestsTable();