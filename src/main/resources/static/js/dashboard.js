
/**
 * ReValue - Dashboard
 *
 * Handles:
 * - Session-based authentication
 * - User profile
 * - Digital wallet
 * - Expiring credits
 * - Loyalty accounts
 * - Points conversion
 * - Credit redemption
 * - Transaction history
 * - Secure logout
 *
 * Requires api.js.
 */

document.addEventListener("DOMContentLoaded", () => {

    // ========================================
    // DOM ELEMENTS
    // ========================================

    const welcomeUser = document.getElementById("welcome-user");
    const userFullName = document.getElementById("user-full-name");
    const userEmail = document.getElementById("user-email");
    const dashboardStatus = document.getElementById("dashboard-status");

    const walletBalance = document.getElementById("wallet-balance");
    const expiringCredits = document.getElementById("expiring-credits");

    const loyaltyAccountsList = document.getElementById(
        "loyalty-accounts-list"
    );

    const convertForm = document.getElementById("convert-form");
    const providerSelect = document.getElementById("provider-id");
    const pointsInput = document.getElementById("points");
    const convertButton = document.getElementById("convert-button");
    const convertStatus = document.getElementById("convert-status");

    const availablePoints = document.getElementById("available-points");
    const conversionRate = document.getElementById("conversion-rate");
    const estimatedCredits = document.getElementById("estimated-credits");

    const redeemForm = document.getElementById("redeem-form");
    const redeemAmount = document.getElementById("redeem-amount");
    const redeemButton = document.getElementById("redeem-button");
    const redeemStatus = document.getElementById("redeem-status");

    const redeemAvailableBalance = document.getElementById(
        "redeem-available-balance"
    );

    const transactionFilter = document.getElementById(
        "transaction-filter"
    );

    const transactionsList = document.getElementById(
        "transactions-list"
    );

    const transactionsStatus = document.getElementById(
        "transactions-status"
    );

    const logoutButton = document.getElementById("logout-button");


    // ========================================
    // DASHBOARD STATE
    // ========================================

    let loyaltyAccounts = [];
    let currentBalance = null;
    let operationInProgress = false;
    let transactionRequestId = 0;


    // ========================================
    // HELPER FUNCTIONS
    // ========================================

    function setStatus(element, message, isError = false) {

        element.textContent = message;

        element.style.color = isError
            ? "#B42318"
            : "#064D43";
    }


    function createElement(tag, className, text) {

        const element = document.createElement(tag);

        if (className) {
            element.className = className;
        }

        if (text != null) {
            element.textContent = text;
        }

        return element;
    }


    function formatNumber(value) {

        if (value == null || !Number.isFinite(Number(value))) {
            return "—";
        }

        return new Intl.NumberFormat("en-IE", {

            maximumFractionDigits: 2

        }).format(Number(value));
    }


    function formatCredits(value) {

        if (value == null || !Number.isFinite(Number(value))) {
            return "— RC";
        }

        return new Intl.NumberFormat("en-IE", {

            minimumFractionDigits: 2,
            maximumFractionDigits: 2

        }).format(Number(value)) + " RC";
    }


    function formatDate(value) {

        if (!value) {
            return "Date unavailable";
        }

        const date = new Date(value);

        if (Number.isNaN(date.getTime())) {
            return "Date unavailable";
        }

        return new Intl.DateTimeFormat("en-IE", {

            day: "2-digit",
            month: "short",
            year: "numeric",
            hour: "2-digit",
            minute: "2-digit"

        }).format(date);
    }


    function showEmptyState(container, message) {

        container.replaceChildren(

            createElement(
                "p",
                "dashboard-empty-state",
                message
            )

        );
    }


    function handleError(element, error, fallbackMessage) {

        if (error.status === 401) {

            window.location.replace("/login.html");

            return;
        }

        setStatus(
            element,
            error.message || fallbackMessage,
            true
        );
    }


    function isValidAmount(value) {

        return /^\d+(\.\d{1,2})?$/.test(value)
            && Number.isFinite(Number(value))
            && Number(value) > 0;
    }


    // ========================================
    // USER PROFILE AND SESSION
    // ========================================

    async function loadUser() {

        const user = await API.me();

        const firstName = user.fullName.trim().split(/\s+/)[0];

        welcomeUser.textContent = `${firstName}.`;

        userFullName.textContent = user.fullName;

        userEmail.textContent = user.email;
    }


    // ========================================
    // DIGITAL WALLET
    // ========================================

    async function loadWallet() {

        currentBalance = null;

        try {

            const wallet = await API.dashboard();

            currentBalance = Number(wallet.availableBalance);

            walletBalance.textContent = formatCredits(
                wallet.availableBalance
            );

            expiringCredits.textContent = formatCredits(
                wallet.expiringCredits
            );

            redeemAvailableBalance.textContent = formatCredits(
                wallet.availableBalance
            );

        } catch (error) {

            walletBalance.textContent = "— RC";

            expiringCredits.textContent = "— RC";

            redeemAvailableBalance.textContent = "— RC";

            throw error;

        } finally {

            updateActionControls();

        }
    }


    // ========================================
    // LOYALTY ACCOUNTS
    // ========================================

    function renderLoyaltyAccounts() {

        loyaltyAccountsList.replaceChildren();

        if (loyaltyAccounts.length === 0) {

            showEmptyState(

                loyaltyAccountsList,

                "No loyalty accounts are currently associated "
                + "with your ReValue account."

            );

            return;
        }


        loyaltyAccounts.forEach((account) => {

            const card = createElement(
                "article",
                "loyalty-account-card"
            );

            const status = createElement(

                "span",

                account.active
                    ? "loyalty-account-status"
                    : "loyalty-account-status inactive",

                account.active
                    ? "Active account"
                    : "Inactive account"

            );

            const name = createElement(
                "h3",
                "",
                account.providerName
            );

            const description = createElement(
                "p",
                "",
                account.providerDescription || ""
            );

            const metrics = createElement(
                "div",
                "loyalty-account-metrics"
            );

            metrics.append(

                createElement(
                    "span",
                    "",
                    "Available points"
                ),

                createElement(
                    "strong",
                    "",
                    formatNumber(account.pointsBalance)
                ),

                createElement(
                    "span",
                    "",
                    "Estimated credits"
                ),

                createElement(
                    "strong",
                    "",
                    formatCredits(account.estimatedCredits)
                )

            );

            card.append(
                status,
                name,
                description,
                metrics
            );

            loyaltyAccountsList.appendChild(card);

        });
    }


    function populateProviderSelect() {

        const previousSelection = providerSelect.value;

        providerSelect.replaceChildren();

        const eligibleAccounts = loyaltyAccounts.filter(

            account =>
                account.active
                && Number(account.pointsBalance) > 0
                && Number(account.conversionRate) > 0

        );

        providerSelect.appendChild(

            new Option(

                eligibleAccounts.length > 0
                    ? "Select a loyalty account"
                    : "No eligible accounts available",

                ""

            )

        );


        eligibleAccounts.forEach((account) => {

            const label =
                `${account.providerName} — `
                + `${formatNumber(account.pointsBalance)} points`;

            providerSelect.appendChild(

                new Option(
                    label,
                    String(account.providerId)
                )

            );

        });


        if (eligibleAccounts.some(

            account =>
                String(account.providerId) === previousSelection

        )) {

            providerSelect.value = previousSelection;

        }

        updateConversionPreview();
    }


    async function loadLoyaltyAccounts() {

        try {

            loyaltyAccounts = await API.loyaltyAccounts();

            renderLoyaltyAccounts();

            populateProviderSelect();

        } catch (error) {

            loyaltyAccounts = [];

            showEmptyState(
                loyaltyAccountsList,
                "Unable to load your loyalty accounts."
            );

            populateProviderSelect();

            throw error;
        }
    }


    // ========================================
    // CONVERSION PREVIEW
    // ========================================

    function getSelectedAccount() {

        return loyaltyAccounts.find(

            account =>
                String(account.providerId) === providerSelect.value
                && account.active
                && Number(account.pointsBalance) > 0
                && Number(account.conversionRate) > 0

        );
    }


    function updateConversionPreview() {

        const account = getSelectedAccount();

        if (!account) {

            availablePoints.textContent = "—";

            conversionRate.textContent = "—";

            estimatedCredits.textContent = "— RC";

            pointsInput.removeAttribute("max");

            updateActionControls();

            return;
        }

        availablePoints.textContent = formatNumber(
            account.pointsBalance
        );

        conversionRate.textContent =

            `${new Intl.NumberFormat("en-IE", {
                maximumFractionDigits: 8
            }).format(Number(account.conversionRate))} RC / point`;

        pointsInput.max = account.pointsBalance;

        const points = Number(pointsInput.value);

        estimatedCredits.textContent = formatCredits(

            points > 0
                ? points * Number(account.conversionRate)
                : 0

        );

        updateActionControls();
    }


    function updateActionControls() {

        const hasEligibleAccounts = loyaltyAccounts.some(

            account =>
                account.active
                && Number(account.pointsBalance) > 0
                && Number(account.conversionRate) > 0

        );

        const selectedAccount = getSelectedAccount();

        const canRedeem =
            Number.isFinite(currentBalance)
            && currentBalance > 0;

        providerSelect.disabled =
            operationInProgress || !hasEligibleAccounts;

        pointsInput.disabled =
            operationInProgress || !selectedAccount;

        convertButton.disabled =
            operationInProgress || !selectedAccount;

        redeemAmount.disabled =
            operationInProgress || !canRedeem;

        redeemButton.disabled =
            operationInProgress || !canRedeem;

        logoutButton.disabled = operationInProgress;

        if (canRedeem) {

            redeemAmount.max = currentBalance;

        } else {

            redeemAmount.removeAttribute("max");

        }
    }


    providerSelect.addEventListener("change", () => {

        pointsInput.value = "";

        setStatus(convertStatus, "");

        updateConversionPreview();

    });


    pointsInput.addEventListener(

        "input",

        updateConversionPreview

    );


    // ========================================
    // TRANSACTION HISTORY
    // ========================================

    function transactionLabel(type) {

        const labels = {

            CONVERSION: "Points conversion",

            REDEMPTION: "Credit redemption",

            EXPIRATION: "Credit expiration"

        };

        return labels[type] || type || "Transaction";
    }


    async function loadTransactions() {

        const requestId = ++transactionRequestId;

        setStatus(
            transactionsStatus,
            "Loading transactions..."
        );

        try {

            const type = transactionFilter.value;

            const transactions = type === "ALL"

                ? await API.transactions()

                : await API.transactionsByType(type);


            // Ignore outdated filter responses.

            if (requestId !== transactionRequestId) {
                return;
            }

            transactionsList.replaceChildren();

            if (transactions.length === 0) {

                showEmptyState(

                    transactionsList,

                    "No transactions available for this selection."

                );

                setStatus(transactionsStatus, "");

                return;
            }


            const list = createElement(
                "ul",
                "transaction-list"
            );


            transactions.forEach((transaction) => {

                const item = createElement(
                    "li",
                    "transaction-item"
                );

                const details = createElement(
                    "div",
                    "transaction-details"
                );

                details.append(

                    createElement(
                        "strong",
                        "",
                        transactionLabel(transaction.type)
                    ),

                    createElement(
                        "span",
                        "transaction-date",
                        formatDate(transaction.createdAt)
                    )

                );


                const amount = Number(transaction.amount);

                let amountClass = "transaction-amount";

                if (transaction.type === "EXPIRATION") {

                    amountClass += " expired";

                } else if (amount > 0) {

                    amountClass += " positive";

                } else if (amount < 0) {

                    amountClass += " negative";

                }


                const amountText =

                    (amount > 0 ? "+" : "")
                    + formatCredits(transaction.amount);


                const amountElement = createElement(

                    "strong",

                    amountClass,

                    amountText

                );


                item.append(details, amountElement);

                list.appendChild(item);

            });


            transactionsList.appendChild(list);

            setStatus(transactionsStatus, "");

        } catch (error) {

            if (requestId !== transactionRequestId) {
                return;
            }

            showEmptyState(
                transactionsList,
                "Transaction history unavailable."
            );

            handleError(

                transactionsStatus,

                error,

                "Unable to load transactions."

            );

        }
    }


    transactionFilter.addEventListener(

        "change",

        loadTransactions

    );


    // ========================================
    // REFRESH DASHBOARD DATA
    // ========================================

    async function refreshDashboard() {

        const results = await Promise.allSettled([

            loadWallet(),

            loadLoyaltyAccounts(),

            loadTransactions()

        ]);

        const failures = results.filter(

            result => result.status === "rejected"

        );

        if (failures.some(

            result => result.reason.status === 401

        )) {

            window.location.replace("/login.html");

            return;
        }

        if (failures.length > 0) {

            setStatus(

                dashboardStatus,

                "Some dashboard information could not be loaded. "
                + "Please refresh the page.",

                true

            );

        } else {

            setStatus(dashboardStatus, "");

        }

        updateActionControls();
    }


    // ========================================
    // POINTS CONVERSION
    // ========================================

    convertForm.addEventListener("submit", async (event) => {

        event.preventDefault();

        if (operationInProgress) {
            return;
        }

        const account = getSelectedAccount();

        const points = Number(pointsInput.value);


        if (!account) {

            setStatus(

                convertStatus,

                "Please select an eligible loyalty account.",

                true

            );

            return;
        }


        if (!isValidAmount(pointsInput.value)) {

            setStatus(

                convertStatus,

                "Please enter a valid amount with up to "
                + "two decimal places.",

                true

            );

            return;
        }


        if (points > Number(account.pointsBalance)) {

            setStatus(

                convertStatus,

                "You do not have enough loyalty points.",

                true

            );

            return;
        }


        operationInProgress = true;

        updateActionControls();

        setStatus(
            convertStatus,
            "Converting your points..."
        );


        try {

            const response = await API.convert(

                Number(account.providerId),

                points

            );

            pointsInput.value = "";

            setStatus(

                convertStatus,

                `Conversion successful. `
                + `${formatCredits(response.credits)} added to your wallet.`

            );

            await refreshDashboard();

        } catch (error) {

            handleError(

                convertStatus,

                error,

                "Unable to convert points."

            );

        } finally {

            operationInProgress = false;

            updateConversionPreview();

        }

    });


    // ========================================
    // CREDIT REDEMPTION
    // ========================================

    redeemForm.addEventListener("submit", async (event) => {

        event.preventDefault();

        if (operationInProgress) {
            return;
        }

        const amount = Number(redeemAmount.value);


        if (!isValidAmount(redeemAmount.value)) {

            setStatus(

                redeemStatus,

                "Please enter a valid credit amount.",

                true

            );

            return;
        }


        if (currentBalance == null || amount > currentBalance) {

            setStatus(

                redeemStatus,

                "Insufficient ReValue Credits.",

                true

            );

            return;
        }


        operationInProgress = true;

        updateActionControls();

        setStatus(
            redeemStatus,
            "Redeeming your credits..."
        );


        try {

            await API.redeem(amount);

            redeemAmount.value = "";

            setStatus(

                redeemStatus,

                `${formatCredits(amount)} redeemed successfully.`

            );

            await refreshDashboard();

        } catch (error) {

            handleError(

                redeemStatus,

                error,

                "Unable to redeem credits."

            );

        } finally {

            operationInProgress = false;

            updateActionControls();

        }

    });


    // ========================================
    // SECURE LOGOUT
    // ========================================

    logoutButton.addEventListener("click", async () => {

        if (operationInProgress) {
            return;
        }

        operationInProgress = true;

        updateActionControls();

        setStatus(dashboardStatus, "Signing out...");

        try {

            await API.logout();

            window.location.replace("/login.html");

        } catch (error) {

            operationInProgress = false;

            updateActionControls();

            handleError(

                dashboardStatus,

                error,

                "Unable to log out. Please try again."

            );

        }

    });


    // ========================================
    // INITIALISE DASHBOARD
    // ========================================

    async function initialiseDashboard() {

        operationInProgress = true;

        updateActionControls();

        setStatus(
            dashboardStatus,
            "Checking your session..."
        );

        try {

            await loadUser();

            setStatus(
                dashboardStatus,
                "Loading your dashboard..."
            );

            await refreshDashboard();

        } catch (error) {

            handleError(

                dashboardStatus,

                error,

                "Unable to initialise your dashboard."

            );

        } finally {

            operationInProgress = false;

            updateActionControls();

        }
    }


    initialiseDashboard();

});
