document.addEventListener("DOMContentLoaded", () => {
    renderNavbar();
});

function renderNavbar() {
    const nav = document.getElementById("nav-menu");
    if (!nav) return;

    const token = localStorage.getItem("token");
    let role = localStorage.getItem("role");

    if (role) role = role.toUpperCase().replace("ROLE_", "");

    let menu = "";

    if (!token) {
        menu = `
            <li><a href="../index.html">Dashboard</a></li>
            <li><a href="../pages/victim-request-page.html">Victim Request</a></li>
            <li><a href="../pages/donation.html">Donations</a></li>
        `;
    } else if (role === "ADMIN") {
        menu = `
            <li><a href="../index.html">Dashboard</a></li>
            <li><a href="../pages/victim-request-page.html">Victim Request</a></li>
            <li><a href="../pages/resource.html">Resources</a></li>
            <li><a href="../pages/donation.html">Donations</a></li>
            <li><a href="../pages/analytics.html">Analytics</a></li>
        `;
    } else if (role === "DONOR") {
        menu = `
            <li><a href="../index.html">Dashboard</a></li>
            <li><a href="../pages/victim-request-page.html">Victim Request</a></li>
            <li><a href="../pages/donation.html">Donations</a></li>
        `;
    } else {
        menu = `
            <li><a href="../index.html">Dashboard</a></li>
            <li><a href="../pages/victim-request-page.html">Victim Request</a></li>
            <li><a href="../pages/donation.html">Donations</a></li>
        `;
    }

    nav.innerHTML = menu;
}