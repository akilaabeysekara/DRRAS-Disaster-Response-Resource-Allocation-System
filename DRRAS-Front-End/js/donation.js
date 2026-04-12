    // Mock data for Donor + Donation entities (matching Java entities)
    let donationsList = [
    {
        id: "DON-001",
        type: "MONETARY",
        donor: { id: "DOR-001", name: "Kasun Perera", email: "kasun@example.com", phone: "0771234567" },
        amount: 25000,
        details: "Bank Transfer",
        createdAt: new Date(Date.now() - 2 * 86400000).toLocaleString()
    },
    {
        id: "DON-002",
        type: "MATERIAL",
        donor: { id: "DOR-002", name: "Amali Fernando", email: "amali@example.com", phone: "0719876543" },
        itemDescription: "Blankets (20 units), Hygiene kits (15)",
        quantity: "35 items",
        createdAt: new Date(Date.now() - 1 * 86400000).toLocaleString()
    },
    {
        id: "DON-003",
        type: "FOOD",
        donor: { id: "DOR-003", name: "Nuwan Rathnayake", email: "nuwan@example.com", phone: "0761122334" },
        foodItems: "Rice 100kg, Drinking water 50 packs",
        createdAt: new Date(Date.now() - 12 * 3600000).toLocaleString()
    },
    {
        id: "DON-004",
        type: "MEDICAL",
        donor: { id: "DOR-004", name: "Dr. Priyani Silva", email: "priyani@example.com", phone: "0785566778" },
        medicalItems: "First aid kits (50), Masks (200)",
        createdAt: new Date(Date.now() - 5 * 3600000).toLocaleString()
    }
    ];

    // Helper: get badge class for donation type
    function getTypeBadge(type) {
    const map = {
    "MONETARY": "type-monetary",
    "MATERIAL": "type-material",
    "FOOD": "type-food",
    "MEDICAL": "type-medical"
};
    return map[type] || "type-monetary";
}

    function getTypeIcon(type) {
    if(type === "MONETARY") return "💰";
    if(type === "MATERIAL") return "📦";
    if(type === "FOOD") return "🍲";
    return "💊";
}

    function getDetailsText(donation) {
    if(donation.type === "MONETARY") return `LKR ${donation.amount?.toLocaleString()} (${donation.details || 'Online'})`;
    if(donation.type === "MATERIAL") return donation.itemDescription || `${donation.quantity} items`;
    if(donation.type === "FOOD") return donation.foodItems || "Food supplies";
    return donation.medicalItems || "Medical supplies";
}

    function renderDonationsTable() {
    const tbody = document.getElementById('donationsTableBody');
    if(donationsList.length === 0) {
    tbody.innerHTML = '<tr><td colspan="5" style="text-align:center;">No donations yet. Be the first!</td></tr>';
    return;
}
    tbody.innerHTML = donationsList.map(d => `
            <tr>
                <td><strong>${d.donor.name}</strong><br><small style="color:#94a3b8;">${d.donor.email}</small></td>
                <td><span class="type-badge ${getTypeBadge(d.type)}">${getTypeIcon(d.type)} ${d.type}</span></td>
                <td>${getDetailsText(d)}</td>
                <td>${d.createdAt || new Date().toLocaleString()}</td>
                <td><span style="color:#10b981;">✓ Received</span></td>
            </tr>
        `).join('');
}

    // Update impact stats
    function updateImpactStats() {
    const totalDonations = donationsList.length;
    let monetaryTotal = 0;
    let materialCount = 0;
    let mealsSupported = 0;

    donationsList.forEach(d => {
    if(d.type === "MONETARY" && d.amount) monetaryTotal += d.amount;
    if(d.type === "MATERIAL") materialCount += 1;
    if(d.type === "FOOD") mealsSupported += 500; // estimate
});
    document.getElementById('totalDonationsCount').innerText = totalDonations;
    document.getElementById('totalMonetary').innerText = `LKR ${monetaryTotal.toLocaleString()}`;
    document.getElementById('totalMaterialItems').innerText = materialCount;
    document.getElementById('totalMeals').innerText = mealsSupported + 500;
}

    // Show toast
    function showToast(message, isError = false) {
    const toast = document.createElement('div');
    toast.className = 'toast-msg';
    toast.style.background = isError ? '#dc2626' : '#10b981';
    toast.innerHTML = `<i class="fas ${isError ? 'fa-exclamation-circle' : 'fa-check-circle'}"></i> ${message}`;
    document.body.appendChild(toast);
    setTimeout(() => toast.remove(), 3200);
}

    // Toggle donation type fields
    const donationTypeSelect = document.getElementById('donationType');
    const monetaryDiv = document.getElementById('monetaryFields');
    const materialDiv = document.getElementById('materialFields');
    const foodDiv = document.getElementById('foodFields');
    const medicalDiv = document.getElementById('medicalFields');

    function toggleFields() {
    const type = donationTypeSelect.value;
    monetaryDiv.style.display = 'none';
    materialDiv.style.display = 'none';
    foodDiv.style.display = 'none';
    medicalDiv.style.display = 'none';
    if(type === 'MONETARY') monetaryDiv.style.display = 'block';
    else if(type === 'MATERIAL') materialDiv.style.display = 'block';
    else if(type === 'FOOD') foodDiv.style.display = 'block';
    else if(type === 'MEDICAL') medicalDiv.style.display = 'block';
}
    donationTypeSelect.addEventListener('change', toggleFields);
    toggleFields();

    // Form submission (matches Donor + Donation entities)
    document.getElementById('donationForm').addEventListener('submit', function(e) {
    e.preventDefault();

    // Get donor fields
    const donorName = document.getElementById('donorName').value.trim();
    const donorEmail = document.getElementById('donorEmail').value.trim();
    const donorPhone = document.getElementById('donorPhone').value.trim();
    const donationType = donationTypeSelect.value;

    // Validate
    if(!donorName || !donorEmail || !donorPhone || !donationType) {
    showToast("Please fill donor name, email, phone and donation type", true);
    return;
}
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if(!emailRegex.test(donorEmail)) {
    showToast("Invalid email format", true);
    return;
}
    const phoneRegex = /^\+?[0-9]{10}$/;
    if(!phoneRegex.test(donorPhone.replace(/\s/g, ''))) {
    showToast("Phone must be 10 digits (optional +)", true);
    return;
}

    let donationDetails = {};
    let detailsText = "";

    if(donationType === "MONETARY") {
    const amount = parseFloat(document.getElementById('amount').value);
    const paymentMethod = document.getElementById('paymentMethod').value;
    if(!amount || amount <= 0) {
    showToast("Please enter a valid amount", true);
    return;
}
    donationDetails = { amount: amount, details: paymentMethod };
    detailsText = `LKR ${amount.toLocaleString()} via ${paymentMethod}`;
}
    else if(donationType === "MATERIAL") {
    const itemDesc = document.getElementById('itemDescription').value.trim();
    const quantity = document.getElementById('quantity').value;
    if(!itemDesc) {
    showToast("Please describe material items", true);
    return;
}
    donationDetails = { itemDescription: itemDesc, quantity: quantity || "1" };
    detailsText = `${itemDesc} (Qty: ${quantity || 1})`;
}
    else if(donationType === "FOOD") {
    const foodItems = document.getElementById('foodItems').value.trim();
    if(!foodItems) {
    showToast("Please describe food items", true);
    return;
}
    donationDetails = { foodItems: foodItems, foodQuantity: document.getElementById('foodQuantity').value };
    detailsText = foodItems;
}
    else if(donationType === "MEDICAL") {
    const medicalItems = document.getElementById('medicalItems').value.trim();
    if(!medicalItems) {
    showToast("Please describe medical supplies", true);
    return;
}
    donationDetails = { medicalItems: medicalItems, expiryDate: document.getElementById('expiryDate').value };
    detailsText = medicalItems;
}

    // Create new Donor (simulate ID)
    const donorId = `DOR-${Math.floor(Math.random() * 9000 + 1000)}`;
    const newDonor = {
    id: donorId,
    name: donorName,
    email: donorEmail,
    phone: donorPhone
};

    // Create Donation entity
    const donationId = `DON-${Math.floor(Math.random() * 9000 + 1000)}`;
    const newDonation = {
    id: donationId,
    type: donationType,
    donor: newDonor,
    createdAt: new Date().toLocaleString(),
    ...donationDetails
};

    // Add to list
    donationsList.unshift(newDonation);
    renderDonationsTable();
    updateImpactStats();

    // Reset form
    document.getElementById('donationForm').reset();
    toggleFields();
    document.getElementById('donorName').value = '';
    document.getElementById('donorEmail').value = '';
    document.getElementById('donorPhone').value = '';

    showToast(`✅ Thank you ${donorName}! Donation #${donationId} recorded.`, false);

    // Simulate thank you message
    setTimeout(() => {
    showToast("🙏 Your support is reaching affected families now", false);
}, 1500);
});

    // Quick actions
    const actionIds = ['reportDisaster', 'requestHelp', 'findShelter', 'donate', 'emergencyGuide'];
    actionIds.forEach(id => {
    const btn = document.getElementById(id);
    if(btn) {
    btn.addEventListener('click', () => {
    if(id === 'donate') {
    window.scrollTo({ top: 0, behavior: 'smooth' });
    showToast("Fill the form above to make a life-saving donation", false);
} else {
    alert(`✅ ${id.replace(/([A-Z])/g, ' $1').trim()} feature | Disaster response team notified.`);
}
});
}
});

    // Initial render
    renderDonationsTable();
    updateImpactStats();