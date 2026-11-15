
/**
 * ReValue - Dashboard
 *
 * Handles:
 * - User session
 * - Wallet balance
 * - Loyalty providers
 * - Points conversion
 * - Transaction history
 * - Logout
 *
 * Requires api.js.
 */

document.addEventListener("DOMContentLoaded", () => {

    // ========================================
    // DOM ELEMENTS
    // ========================================

    const welcomeUser = document.getElementById("welcome-user");
    const dashboardStatus = document.getElementById("dashboard-status");
    const walletBalance = document.getElementById("wallet-balance");

    const convertForm = document.getElementById("convert-form");
    const providerSelect = document.getElementById("provider-id");
    const pointsInput = document.getElementById("points");
    const convertStatus = document.getElementById("convert-status");

    const transactionsList = document.getElementById("transactions-list");
    const logoutButton = document.getElementById("logout-button");


    // ========================================
    // SESSION
    // ========================================

    const token = sessionStorage.getItem("revalueToken");
    const userId = sessionStorage.getItem("revalueUserId");

    function clearSession() {
        sessionStorage.removeItem("revalueToken");
        sessionStorage.removeItem("revalueUserId");
    }

    function redirectToLogin() {
        window.location.replace("/login.html");
    }


    // ========================================
    // STATUS MESSAGES
    // ========================================

    function setStatus(element, message, isError = false) {

        if (!element) {
            return;
        }

        element.textContent = message;
        element.style.color = isError
            ? "#B42318"
            : "#064D43";
    }


    // ========================================
    // FORMAT CREDITS
    // ========================================

    function formatCredits(value) {

        const amount = Number(value);

        if (!Number.isFinite(amount)) {
            return "— RC";
        }

        return `${new Intl.NumberFormat("en-IE", {
            maximumFractionDigits: 2
        }).format(amount)} RC`;
    }


    // ========================================
    // LOAD WALLET
    // ========================================

    async function loadWallet() {

        setStatus(dashboardStatus, "Loading your wallet...");

        try {

            const data = await API.dashboard(userId);

            /*
             * The response field names below are
             * provisional until we inspect the
             * actual backend response.
             */

            const balance =
                data?.balance ??
                data?.walletBalance ??
                data?.availableBalance ??
                data?.credits;

            walletBalance.textContent = formatCredits(balance);

            const name =
                data?.fullName ??
                data?.userName ??
                data?.name;

            if (name && welcomeUser) {
                welcomeUser.textContent = `WELCOME, ${name}`;
            }

            setStatus(dashboardStatus, "");

        } catch (error) {

            walletBalance.textContent = "— RC";

            setStatus(
                dashboardStatus,
                error.message || "Unable to load your wallet.",
                true
            );

        }
    }


    // ========================================
    // LOAD TRANSACTIONS
    // ========================================

    async function loadTransactions() {

        if (!transactionsList) {
            return;
        }

        transactionsList.textContent = "Loading transactions...";

        try {

            const response = await API.transactions(userId);

            const transactions = Array.isArray(response)
                ? response
                : response?.transactions ?? [];

            transactionsList.replaceChildren();

            if (transactions.length === 0) {
                transactionsList.textContent =
                    "No transactions available yet.";
                return;
            }

            const list = document.createElement("ul");
            list.className = "transaction-list";

            transactions.forEach((transaction) => {

                const item = document.createElement("li");
                item.className = "transaction-item";

                const description = document.createElement("span");

                description.textContent =
                    transaction.description ??
                    transaction.type ??
                    "Transaction";

                const amount = document.createElement("strong");

                amount.textContent = formatCredits(
                    transaction.amount ??
                    transaction.credits ??
                    transaction.creditAmount
                );

                item.append(description, amount);
                list.appendChild(item);

            });

            transactionsList.appendChild(list);

        } catch (error) {

            setStatus(
                transactionsList,
                error.message || "Unable to load transactions.",
                true
            );

        }
    }


    // ========================================
    // LOAD LOYALTY PROVIDERS
    // ========================================

    async function loadProviders() {

        if (!providerSelect) {
            return;
        }

        providerSelect.replaceChildren();

        const placeholder = document.createElement("option");
        placeholder.value = "";
        placeholder.textContent = "Select a provider";

        providerSelect.appendChild(placeholder);

        /*
         * The current API client does not yet
         * define a provider-listing method.
         *
         * Do not guess an endpoint here.
         */

        if (typeof API.providers !== "function") {

            placeholder.textContent =
                "Providers unavailable";

            setStatus(
                convertStatus,
                "Provider API integration is not configured yet.",
                true
            );

            return;
        }

        try {

            const response = await API.providers();

            const providers = Array.isArray(response)
                ? response
                : response?.providers ?? [];

            providers.forEach((provider) => {

                const option = document.createElement("option");

                option.value =
                    provider.id ??
                    provider.providerId ??
                    "";

                option.textContent =
                    provider.name ??
                    provider.providerName ??
                    "Unnamed provider";

                providerSelect.appendChild(option);

            });

        } catch (error) {

            setStatus(
                convertStatus,
                error.message || "Unable to load providers.",
                true
            );

        }
    }


    // ========================================
    // CONVERT LOYALTY POINTS
    // ========================================

    if (convertForm) {

        convertForm.addEventListener("submit", async (event) => {

            event.preventDefault();

            const providerId = providerSelect.value;
            const points = Number(pointsInput.value);

            if (!providerId) {

                setStatus(
                    convertStatus,
                    "Please select a loyalty provider.",
                    true
                );

                return;
            }

            if (!Number.isSafeInteger(points) || points <= 0) {

                setStatus(
                    convertStatus,
                    "Please enter a valid number of points.",
                    true
                );

                return;
            }

            /*
             * The conversion endpoint must be
             * confirmed against ConversionController.
             */

            if (typeof API.convert !== "function") {

                setStatus(
                    convertStatus,
                    "Conversion API integration is not configured yet.",
                    true
                );

                return;
            }

            const submitButton = convertForm.querySelector(
                'button[type="submit"]'
            );

            submitButton.disabled = true;

            setStatus(convertStatus, "Converting your points...");

            try {

                await API.convert({
                    userId,
                    providerId,
                    points
                });

                setStatus(
                    convertStatus,
                    "Points converted successfully."
                );

                pointsInput.value = "";

                await Promise.all([
                    loadWallet(),
                    loadTransactions()
                ]);

            } catch (error) {

                setStatus(
                    convertStatus,
                    error.message || "Unable to convert points.",
                    true
                );

            } finally {

                submitButton.disabled = false;

            }

        });

    }


    // ========================================
    // LOGOUT
    // ========================================

    if (logoutButton) {

        logoutButton.addEventListener("click", () => {

            clearSession();
            redirectToLogin();

        });

    }


    // ========================================
    // INITIALISE DASHBOARD
    // ========================================

    async function initialiseDashboard() {

        if (!token || !userId) {

            setStatus(
                dashboardStatus,
                "Your session has expired. Redirecting..."
            );

            redirectToLogin();
            return;
        }

        await Promise.all([
            loadWallet(),
            loadTransactions(),
            loadProviders()
        ]);

    }

    initialiseDashboard();

});
