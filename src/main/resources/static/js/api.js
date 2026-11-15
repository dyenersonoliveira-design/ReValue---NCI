
/**
 * ReValue API Client
 *
 * Centralises HTTP requests between the frontend
 * and the Spring Boot backend.
 */

const API = {

    /**
     * Sends an HTTP request to the backend.
     *
     * @param {string} path - API endpoint.
     * @param {Object} options - Fetch configuration.
     * @returns {Promise<any>} Parsed response.
     */
    async request(path, options = {}) {

        const token = sessionStorage.getItem("revalueToken");

        const headers = {
            "Content-Type": "application/json",
            ...(options.headers || {})
        };

        // Include the authentication token when available.
        if (token) {
            headers.Authorization = `Bearer ${token}`;
        }

        const response = await fetch(path, {
            ...options,
            headers
        });

        // Handle unsuccessful HTTP responses.
        if (!response.ok) {

            const body = await response.text();

            throw new Error(
                `HTTP ${response.status}: ${body || response.statusText}`
            );
        }

        // HTTP 204 indicates a successful response without content.
        if (response.status === 204) {
            return null;
        }

        return response.json();
    },


    // ========================================
    // AUTHENTICATION
    // ========================================

    /**
     * Authenticates an existing user.
     *
     * @param {string} email
     * @param {string} password
     */
    login(email, password) {

        return this.request("/api/auth/login", {
            method: "POST",
            body: JSON.stringify({
                email,
                password
            })
        });
    },


    /**
     * Registers a new user.
     *
     * The endpoint and payload must match
     * the Spring Boot registration controller.
     */
    register(fullName, email, password) {

        return this.request("/api/auth/register", {
            method: "POST",
            body: JSON.stringify({
                fullName,
                email,
                password
            })
        });
    },


    // ========================================
    // USER DASHBOARD
    // ========================================

    /**
     * Retrieves wallet and dashboard information.
     *
     * @param {number|string} userId
     */
    dashboard(userId) {

        return this.request(
            `/api/wallet/dashboard/${encodeURIComponent(userId)}`
        );
    },


    // ========================================
    // TRANSACTIONS
    // ========================================

    /**
     * Retrieves the transaction history of a user.
     *
     * @param {number|string} userId
     */
    transactions(userId) {

        return this.request(
            `/api/transactions/user/${encodeURIComponent(userId)}`
        );

        providers() {
            return this.request("/api/providers");
        }

    }

};
