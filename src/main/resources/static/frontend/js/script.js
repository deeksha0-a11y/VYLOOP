
// ==========================================
// VYLOOP - MAIN JAVASCRIPT
// ==========================================

// SWITCH TO REGISTER
window.showRegister = function () {
    document.getElementById("loginContainer").style.display = "none";
    document.getElementById("registerContainer").style.display = "block";
};

// SWITCH TO LOGIN
window.showLogin = function () {
    document.getElementById("registerContainer").style.display = "none";
    document.getElementById("loginContainer").style.display = "block";
};

// PASSWORD VISIBILITY
window.togglePassword = function (inputId, button) {
    const input = document.getElementById(inputId);

    if (!input) return;

    if (input.type === "password") {
        input.type = "text";
        button.textContent = "🙈";
    } else {
        input.type = "password";
        button.textContent = "👁";
    }
};

// ==========================================
// REGISTRATION
// ==========================================

document.addEventListener("DOMContentLoaded", function () {
    const registerForm = document.getElementById("registerForm");

    if (!registerForm) return;

    registerForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const name = document.getElementById("fullName").value.trim();
        const email = document.getElementById("registerEmail").value.trim();
        const password = document.getElementById("registerPassword").value;
        const confirmPassword = document.getElementById("confirmPassword").value;

        if (!name || !email || !password || !confirmPassword) {
            alert("Please fill in all registration details.");
            return;
        }

        if (password !== confirmPassword) {
            alert("Passwords do not match!");
            return;
        }

        try {
            await apiRequest("/api/auth/register", "POST", {
                name: name,
                email: email,
                password: password
            });

            alert("Registration successful! Please login.");

            registerForm.reset();
            window.showLogin();

        } catch (error) {
            alert("Registration failed: " + error.message);
            console.error("Registration error:", error);
        }
    });
});

// ==========================================
// LOGIN
// ==========================================

document.addEventListener("DOMContentLoaded", function () {
    const loginForm = document.getElementById("loginForm");

    if (!loginForm) return;

    loginForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;

        if (!email || !password) {
            alert("Please enter your email and password.");
            return;
        }

        const submitButton = loginForm.querySelector(
            'button[type="submit"]'
        );

        if (submitButton) submitButton.disabled = true;

        try {
            const response = await apiRequest(
                "/api/auth/login",
                "POST",
                {
                    email: email,
                    password: password
                }
            );

            if (!response?.accessToken || !response?.refreshToken) {
                throw new Error("Login response did not contain valid tokens.");
            }

            localStorage.setItem("accessToken", response.accessToken);
            localStorage.setItem("refreshToken", response.refreshToken);

            alert("Login successful! Welcome to VYLOOP.");

            // AUTOMATICALLY OPEN HOME PAGE
            window.location.replace("home.html");

        } catch (error) {
            alert("Login failed: " + error.message);
            console.error("Login error:", error);

            if (submitButton) submitButton.disabled = false;
        }
    });
});
