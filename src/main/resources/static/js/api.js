
/**
 * ReValue - API Client
 *
 * Centralises HTTP communication between
 * the frontend and the Spring Boot backend.
 *
 * Authentication: HTTP Session
 * Security: Spring Security and CSRF
 * Data format: JSON
 */

const API = {

    // ========================================
    // CSRF PROTECTION
    // ========================================

    /**
     * Retrieves the current CSRF token
     * from the backend.
     */
    async getCsrfToken() {

        return this.request("/api/auth/csrf");

    },


    // ========================================
    // CENTRAL HTTP REQUEST
    // ========================================

    /**
     * Sends an HTTP request to the backend.
     *
     * @param {string} path
     * @param {Object} options
     * @returns {Promise<any>}
     */
    async request(path, options = {}) {

        const method = (options.method || "GET")
            .toUpperCase();

        const headers = new Headers(
            options.headers || {}
        );

        headers.set("Accept", "application/json");

        if (options.body != null) {

            headers.set(
                "Content-Type",
                "application/json"
            );

        }


        // CSRF protection for state-changing requests.

        if (!["GET", "HEAD", "OPTIONS"].includes(method)) {

            const csrf = await this.getCsrfToken();

            if (!csrf || !csrf.token || !csrf.headerName) {

                throw new Error(
                    "Unable to initialise request security."
                );

            }

            headers.set(
                csrf.headerName,
                csrf.token
            );

        }


        // Send request with the HTTP session cookie.

        const response = await fetch(path, {

            ...options,

            method,

            headers,

            credentials: "same-origin"

        });


        // Successful response without content.

        if (response.status === 204) {

            return null;

        }


        // Parse response.

        const contentType =
            response.headers.get("Content-Type") || "";

        let data = null;

        if (contentType.includes("application/json")) {

            data = await response.json();

        } else {

            data = await response.text();

        }


        // Handle unsuccessful HTTP responses.

        if (!response.ok) {

            const message =
                data && typeof data === "object"
                    ? data.message
                    : null;

            const error = new Error(

                message ||
                `Request failed (HTTP ${response.status}).`

            );

            error.status = response.status;

            throw error;

        }

        return data;

    },


    // ========================================
    // AUTHENTICATION
    // ========================================

    /**
     * Authenticates an existing user.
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


    /**
     * Retrieves the authenticated user.
     */
    me() {

        return this.request("/api/auth/me");

    },


    /**
     * Terminates the authenticated session.
     */
    logout() {

        return this.request("/api/auth/logout", {

            method: "POST"

        });

    },


    // ========================================
    // USER DASHBOARD
    // ========================================

    /**
     * Retrieves the authenticated user's
     * wallet and dashboard information.
     */
    dashboard() {

        return this.request("/api/wallet/dashboard");

    },


    // ========================================
    // LOYALTY PROVIDERS
    // ========================================

    /**
     * Retrieves active loyalty providers.
     */
    providers() {

        return this.request("/api/providers");

    },


    /**
     * Retrieves a specific loyalty provider.
     */
    provider(providerId) {

        return this.request(

            `/api/providers/${encodeURIComponent(providerId)}`

        );

    },


    // ========================================
    // LOYALTY ACCOUNTS
    // ========================================

    /**
     * Retrieves the authenticated user's
     * simulated loyalty accounts.
     */
    loyaltyAccounts() {

        return this.request("/api/loyalty-accounts");

    },


    // ========================================
    // POINT CONVERSION
    // ========================================

    /**
     * Converts eligible loyalty points
     * into ReValue Credits.
     */
    convert(providerId, points) {

        return this.request("/api/conversions", {

            method: "POST",

            body: JSON.stringify({

                providerId,

                points

            })

        });

    },


    // ========================================
    // CREDIT REDEMPTION
    // ========================================

    /**
     * Redeems available ReValue Credits.
     */
    redeem(amount) {

        return this.request("/api/redemptions", {

            method: "POST",

            body: JSON.stringify({

                amount

            })

        });

    },


    // ========================================
    // TRANSACTION HISTORY
    // ========================================

    /**
     * Retrieves the authenticated user's
     * transaction history.
     */
    transactions() {

        return this.request("/api/transactions");

    },


    /**
     * Retrieves transactions filtered by type.
     */

    transactionsByType(type) {

        return this.request(
            `/api/transactions/type/${encodeURIComponent(type)}`
        );

    },

    // ========================================
    // ADMIN PROFILE
    // ========================================

    /**
     * Retrieves registered regular users.
     */
    adminUsers() {

        return this.request("/api/admin/users");

    },

    /**
     * Retrieves active loyalty providers
     * for administrative point allocation.
     */
    adminProviders() {

        return this.request("/api/admin/providers");

    },

    /**
     * Allocates simulated loyalty points
     * to a selected user.
     */
    allocatePoints(userId, providerId, points, reason) {

        return this.request("/api/admin/points/allocate", {

            method: "POST",

            body: JSON.stringify({
                userId,
                providerId,
                points,
                reason
            })

        });

    },

    /**
     * Retrieves recent administrative
     * point allocation history.
     */
    adminAllocations() {

        return this.request("/api/admin/allocations");

    }

};
