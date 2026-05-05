//Get elements
const form = document.getElementById("loginForm");
const emailInput = document.getElementById("email");
const passwordInput = document.getElementById("password");
const loginBtn = document.getElementById("loginBtn");
const btnText = document.querySelector(".btn-text");
const btnLoader = document.querySelector(".btn-loader");

//Toast elements
const toast = document.getElementById("alertToast");
const toastMessage = document.getElementById("toastMessage");
const toastIcon = document.getElementById("toastIcon");
const toastClose = document.querySelector(".toast-close");

//Form submit
form.addEventListener("submit", async (e) => {
    e.preventDefault();

    const email = emailInput.value;
    const password = passwordInput.value;

    //Show loader
    btnText.style.display = "none";
    btnLoader.style.display = "inline-block";
    loginBtn.disabled = true;

    try {
        const response = await fetch("http://localhost:8080/api/v1/auth/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ email, password })
        });

        const result = await response.json();

        if (response.ok) {
            //Save token
            const token = result.data.token;
            const role = result.data.role;
            localStorage.setItem("token", token);
            localStorage.setItem("role", role);

            showToast("Login successful", "success");

            //Redirect (change to your dashboard page)
            setTimeout(() => {
                window.location.href = "../index.html";
            }, 1000);

        } else {
            showToast(result.message || "Login failed", "error");
        }

    } catch (error) {
        showToast("Server error", "error");
    }

    //Reset button
    btnText.style.display = "inline";
    btnLoader.style.display = "none";
    loginBtn.disabled = false;
});

//Toast function
function showToast(message, type) {
    toast.style.display = "flex";
    toastMessage.textContent = message;

    if (type === "success") {
        toastIcon.className = "fas fa-check-circle";
    } else {
        toastIcon.className = "fas fa-times-circle";
    }

    setTimeout(() => {
        toast.style.display = "none";
    }, 3000);
}

//Close toast manually
toastClose.addEventListener("click", () => {
    toast.style.display = "none";
});

//Toggle password
document.getElementById("togglePassword").addEventListener("click", () => {
    const type = passwordInput.type === "password" ? "text" : "password";
    passwordInput.type = type;
});