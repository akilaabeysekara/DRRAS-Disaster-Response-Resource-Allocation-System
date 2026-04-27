// Resource data (matching typical resource management entities)
let resources = [
    { id: "RES-001", name: "Emergency Rescue Boats", type: "EMERGENCY", description: "Inflatable rescue boats with oars", quantity: 12, available: 8, location: "Kalutara Depot", status: "available", unit: "boats" },
    { id: "RES-002", name: "First Aid Kits", type: "MEDICAL", description: "Comprehensive trauma first aid", quantity: 250, available: 142, location: "Matugama Medical Hub", status: "available", unit: "kits" },
    { id: "RES-003", name: "Emergency Shelter Tents", type: "SHELTER", description: "Family-sized waterproof tents", quantity: 85, available: 45, location: "Panadura Camp", status: "available", unit: "tents" },
    { id: "RES-004", name: "Drinking Water (Bottles)", type: "FOOD", description: "500ml bottled water", quantity: 5000, available: 2100, location: "Kalutara Warehouse", status: "available", unit: "bottles" },
    { id: "RES-005", name: "Ambulances", type: "MEDICAL", description: "Fully equipped ambulances", quantity: 8, available: 3, location: "Regional Hospital", status: "limited", unit: "vehicles" },
    { id: "RES-006", name: "Food Supply Packs", type: "FOOD", description: "Dry ration packs (rice, lentils, etc)", quantity: 1200, available: 620, location: "Distribution Center", status: "available", unit: "packs" },
    { id: "RES-007", name: "Search & Rescue Teams", type: "EMERGENCY", description: "Trained personnel with gear", quantity: 6, available: 2, location: "Headquarters", status: "limited", unit: "teams" },
    { id: "RES-008", name: "Blankets & Bedding", type: "SHELTER", description: "Thermal blankets", quantity: 800, available: 350, location: "Matugama Shelter", status: "available", unit: "blankets" },
    { id: "RES-009", name: "Water Purification Units", type: "EQUIPMENT", description: "Portable water filters", quantity: 15, available: 9, location: "Field Operations", status: "available", unit: "units" },
    { id: "RES-010", name: "4x4 Rescue Vehicles", type: "TRANSPORT", description: "Off-road vehicles for flood zones", quantity: 12, available: 5, location: "Motor Pool", status: "limited", unit: "vehicles" },
    { id: "RES-011", name: "Medical Oxygen Cylinders", type: "MEDICAL", description: "Portable oxygen", quantity: 45, available: 18, location: "Medical Warehouse", status: "limited", unit: "cylinders" },
    { id: "RES-012", name: "Communication Radios", type: "EQUIPMENT", description: "Two-way radios", quantity: 60, available: 32, location: "Command Center", status: "available", unit: "units" }
];

// Allocation requests
let allocations = [
    { id: "ALLOC-001", resourceId: "RES-001", resourceName: "Rescue Boats", requestedBy: "Kalutara Control", quantity: 3, location: "Kalutara North", status: "APPROVED", date: new Date(Date.now() - 5 * 3600000).toLocaleString() },
    { id: "ALLOC-002", resourceId: "RES-002", resourceName: "First Aid Kits", requestedBy: "Matugama Clinic", quantity: 50, location: "Matugama", status: "DISPATCHED", date: new Date(Date.now() - 8 * 3600000).toLocaleString() },
    { id: "ALLOC-003", resourceId: "RES-005", resourceName: "Ambulances", requestedBy: "Emergency Ops", quantity: 2, location: "Panadura", status: "PENDING", date: new Date(Date.now() - 2 * 3600000).toLocaleString() }
];

let currentFilter = "all";

// Helper: get type badge class
function getTypeClass(type) {
    const map = { EMERGENCY: "type-emergency", MEDICAL: "type-medical", SHELTER: "type-shelter", FOOD: "type-food", TRANSPORT: "type-transport", EQUIPMENT: "type-equipment" };
    return map[type] || "type-emergency";
}

function getStatusClass(status) {
    if(status === "available") return "status-available";
    if(status === "limited") return "status-limited";
    return "status-depleted";
}

function getStatusText(status) {
    if(status === "available") return "✓ Available";
    if(status === "limited") return "⚠️ Limited";
    return "✗ Depleted";
}

function getResourceStatusFromAvailable(res) {
    if(res.available <= 0) return "depleted";
    if(res.available < res.quantity * 0.3) return "limited";
    return "available";
}

function updateStats() {
    document.getElementById('totalResources').innerText = resources.length;
    let availableCount = resources.filter(r => getResourceStatusFromAvailable(r) === "available").length;
    document.getElementById('availableResources').innerText = availableCount;
    document.getElementById('allocatedToday').innerText = allocations.filter(a => a.status === "APPROVED" || a.status === "DISPATCHED").length;
    let totalServed = allocations.reduce((sum, a) => sum + (a.quantity || 0), 0) * 5;
    document.getElementById('servedVictims').innerText = totalServed || 1240;
}

function renderResources() {
    const grid = document.getElementById('resourcesGrid');
    let filtered = currentFilter === "all" ? resources : resources.filter(r => r.type === currentFilter);

    if(filtered.length === 0) {
        grid.innerHTML = '<div style="grid-column:1/-1; text-align:center; padding:2rem;">No resources found in this category</div>';
        return;
    }

    grid.innerHTML = filtered.map(res => {
        const resStatus = getResourceStatusFromAvailable(res);
        return `
                <div class="resource-card">
                    <div class="resource-header">
                        <span class="resource-type ${getTypeClass(res.type)}"><i class="fas ${res.type === 'EMERGENCY' ? 'fa-bell' : (res.type === 'MEDICAL' ? 'fa-briefcase-medical' : (res.type === 'FOOD' ? 'fa-utensils' : (res.type === 'SHELTER' ? 'fa-home' : 'fa-tools')))}"></i> ${res.type}</span>
                        <span class="resource-status ${getStatusClass(resStatus)}">${getStatusText(resStatus)}</span>
                    </div>
                    <div class="resource-title">${res.name}</div>
                    <div class="resource-desc">${res.description}</div>
                    <div class="resource-meta">
                        <span class="resource-quantity"><i class="fas fa-cubes"></i> ${res.available} / ${res.quantity} ${res.unit}</span>
                        <span class="resource-location"><i class="fas fa-map-marker-alt"></i> ${res.location}</span>
                        <button class="request-btn" data-id="${res.id}" data-name="${res.name}" data-available="${res.available}"><i class="fas fa-hand-holding"></i> Request</button>
                    </div>
                </div>
            `;
    }).join('');

    // Attach request button events
    document.querySelectorAll('.request-btn').forEach(btn => {
        btn.addEventListener('click', (e) => {
            const resourceId = btn.getAttribute('data-id');
            const resourceName = btn.getAttribute('data-name');
            const available = parseInt(btn.getAttribute('data-available'));
            showRequestDialog(resourceId, resourceName, available);
        });
    });
}

function showRequestDialog(resourceId, resourceName, available) {
    const quantity = prompt(`Request ${resourceName}\nAvailable: ${available}\nEnter quantity needed:`, "1");
    if(quantity && !isNaN(parseInt(quantity))) {
        const qty = parseInt(quantity);
        if(qty <= 0) {
            showToast("Invalid quantity", true);
            return;
        }
        if(qty > available) {
            showToast(`Only ${available} units available`, true);
            return;
        }
        // Create allocation request
        const newAlloc = {
            id: `ALLOC-${Math.floor(Math.random() * 9000 + 1000)}`,
            resourceId: resourceId,
            resourceName: resourceName,
            requestedBy: "Field Coordinator",
            quantity: qty,
            location: "Kalutara Region",
            status: "PENDING",
            date: new Date().toLocaleString()
        };
        allocations.unshift(newAlloc);
        renderAllocations();
        updateStats();
        showToast(`Request for ${qty} x ${resourceName} submitted. Awaiting approval.`, false);

        // Simulate auto-approval for demo (after 3 sec)
        setTimeout(() => {
            const idx = allocations.findIndex(a => a.id === newAlloc.id);
            if(idx !== -1 && allocations[idx].status === "PENDING") {
                allocations[idx].status = "APPROVED";
                // Update resource availability
                const resIdx = resources.findIndex(r => r.id === resourceId);
                if(resIdx !== -1) {
                    resources[resIdx].available = Math.max(0, resources[resIdx].available - qty);
                }
                renderResources();
                renderAllocations();
                updateStats();
                showToast(`✅ Request approved! ${qty} x ${resourceName} allocated.`, false);
            }
        }, 3000);
    }
}

function renderAllocations() {
    const tbody = document.getElementById('allocationTableBody');
    if(allocations.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" style="text-align:center;">No allocation requests</td></tr>';
        return;
    }
    tbody.innerHTML = allocations.map(alloc => {
        let statusClass = alloc.status === "PENDING" ? "alloc-pending" : (alloc.status === "APPROVED" ? "alloc-approved" : "alloc-dispatched");
        return `
                <tr>
                    <td><strong>${alloc.resourceName}</strong></td>
                    <td>${alloc.requestedBy}</td>
                    <td>${alloc.quantity}</td>
                    <td>${alloc.location}</td>
                    <td><span class="alloc-badge ${statusClass}">${alloc.status}</span></td>
                    <td>${alloc.status === "PENDING" ? `<button class="request-btn" style="background:#475569;" onclick="approveAlloc('${alloc.id}')">Approve</button>` : '<i class="fas fa-check-circle" style="color:#10b981;"></i>'}</td>
                </tr>
            `;
    }).join('');
}

// Global approve function
window.approveAlloc = function(allocId) {
    const alloc = allocations.find(a => a.id === allocId);
    if(alloc && alloc.status === "PENDING") {
        alloc.status = "APPROVED";
        // Reduce resource availability
        const resource = resources.find(r => r.id === alloc.resourceId);
        if(resource && resource.available >= alloc.quantity) {
            resource.available -= alloc.quantity;
        }
        renderResources();
        renderAllocations();
        updateStats();
        showToast(`Allocation approved: ${alloc.quantity} x ${alloc.resourceName}`, false);
    }
};

function showToast(message, isError = false) {
    const toast = document.createElement('div');
    toast.className = 'toast-msg';
    toast.style.background = isError ? '#dc2626' : '#10b981';
    toast.innerHTML = `<i class="fas ${isError ? 'fa-exclamation-circle' : 'fa-check-circle'}"></i> ${message}`;
    document.body.appendChild(toast);
    setTimeout(() => toast.remove(), 3200);
}

// Tab filtering
document.querySelectorAll('.tab-btn').forEach(btn => {
    btn.addEventListener('click', () => {
        document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
        btn.classList.add('active');
        currentFilter = btn.getAttribute('data-filter');
        renderResources();
    });
});

// Quick actions
const actionIds = ['reportDisaster', 'requestHelp', 'findShelter', 'donate', 'emergencyGuide'];
actionIds.forEach(id => {
    const btn = document.getElementById(id);
    if(btn) {
        btn.addEventListener('click', () => {
            if(id === 'requestHelp') {
                alert("✅ Help request forwarded to resource coordinators. A team will contact you.");
            } else if(id === 'findShelter') {
                alert("🏠 Shelter map: Nearest shelters available at Kalutara Central College, Panadura Indoor Stadium, Matugama Town Hall.");
            } else {
                alert(`✅ ${id.replace(/([A-Z])/g, ' $1').trim()} feature | Disaster response team notified.`);
            }
        });
    }
});

// Initial render
renderResources();
renderAllocations();
updateStats();