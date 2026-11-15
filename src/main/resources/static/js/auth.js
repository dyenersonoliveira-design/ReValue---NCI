
/**
 * ReValue - Authentication
 *
 * Handles user login and registration.
 * Uses the API client defined in api.js.
 */

document.addEventListener("DOMContentLoaded", () => {

    const loginForm = document.getElementById("login-form");
    const registerForm = document.getElementById("register-form");
    const authStatus = document.getElementById("auth-status");


    // ========================================
    // STATUS MESSAGES
    // ========================================

    function showStatus(message, isError = false) {

        if (!authStatus) {
            return;
        }

        authStatus.textContent = message;
        authStatus.style.color = isError
            ? "#B42318"
            : "#064D43";
    }


    // ========================================
    // LOGIN
    // ========================================

    if (loginForm) {

        loginForm.addEventListener("submit", async (event) => {

            event.preventDefault();

            const email = document.getElementById("email").value.trim();
            const password = document.getElementById("password").value;

            const submitButton = loginForm.querySelector(
                'button[type="submit"]'
            );

            submitButton.disabled = true;

            showStatus("Signing in...");

            try {

                const response = await API.login(email, password);

                /*
                 * Expected login response:
                 *
                 * {
                 *     token: "...",
                 *     userId: 1
                 * }
                 *
                 * Confirm the actual response
                 * structure with the backend.
                 */

                if (!response || !response.token) {
                    throw new Error(
                        "Login succeeded, but no authentication token was returned."
                    );
                }

                sessionStorage.setItem(
                    "revalueToken",
                    response.token
                );

                if (response.userId != null) {
                    sessionStorage.setItem(
                        "revalueUserId",
                        String(response.userId)
                    );
                }

                showStatus("Login successful. Redirecting...");

                window.location.href = "/dashboard.html";

            } catch (error) {

                showStatus(
                    error.message || "Unable to log in.",
                    true
                );

            } finally {

                submitButton.disabled = false;

            }

        });

    }


    // ========================================
    // REGISTRATION
    // ========================================

    if (registerForm) {

        registerForm.addEventListener("submit", async (event) => {

            event.preventDefault();

            const fullName = document.getElementById("fullName").value.trim();
            const email = document.getElementById("email").value.trim();
            const password = document.getElementById("password").value;

            const confirmPassword = document.getElementById(
                "confirmPassword"
            ).value;

            const submitButton = registerForm.querySelector(
                'button[type="submit"]'
            );


            // Validate matching passwords.
            if (password !== confirmPassword) {

                showStatus(
                    "Passwords do not match.",
                    true
                );

                return;
            }


            // Validate minimum password length.
            if (password.length < 8) {

                showStatus(
                    "Password must contain at least 8 characters.",
                    true
                );

                return;
            }


            submitButton.disabled = true;

            showStatus("Creating your account...");

            try {

                await API.register(fullName, email, password);

                showStatus(
                    "Account created successfully. Redirecting to login..."
                );

                window.location.href = "/login.html";

            } catch (error) {

                showStatus(
                    error.message || "Unable to create account.",
                    true
                );

            } finally {

                submitButton.disabled = false;

            }

        });

    }

});
