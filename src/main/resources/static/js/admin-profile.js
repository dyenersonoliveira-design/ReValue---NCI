
/**
 * ReValue - Admin Profile
 *
 * Handles:
 * - Administrator authentication
 * - Administrative overview
 * - Registered users
 * - Active loyalty providers
 * - Simulated loyalty point allocation
 * - Allocation history
 * - Secure logout
 *
 * Requires api.js.
 */

document.addEventListener("DOMContentLoaded", () => {

    // ========================================
    // DOM ELEMENTS
    // ========================================

    const adminFullName = document.getElementById("admin-full-name");
    const adminEmail = document.getElementById("admin-email");
    const adminStatus = document.getElementById("admin-status");

    const totalUsers = document.getElementById("total-users");
    const totalProviders = document.getElementById("total-providers");
    const totalAllocations = document.getElementById("total-allocations");

    const allocationForm = document.getElementById("allocation-form");
    const userSelect = document.getElementById("allocation-user");
    const providerSelect = document.getElementById("allocation-provider");
    const pointsInput = document.getElementById("allocation-points");
    const reasonInput = document.getElementById("allocation-reason");
    const allocationButton = document.getElementById("allocation-button");
    const allocationStatus = document.getElementById("allocation-status");

    const allocationsList = document.getElementById("allocations-list");
    const historyStatus = document.getElementById("history-status");

    const refreshButton = document.getElementById(
        "refresh-allocations-button"
    );

    const logoutButton = document.getElementById("logout-button");


    // ========================================
    // ADMIN PROFILE STATE
    // ========================================

    const MAX_POINTS = 9999999999999.99;

    let users = [];
    let providers = [];

    let administratorVerified = false;
    let allocationDataReady = false;
    let operationInProgress = false;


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

            administratorVerified = false;

            updateActionControls();

            window.location.replace("/login.html");

            return;
        }

        if (error.status === 403) {

            administratorVerified = false;

            updateActionControls();

            setStatus(
                adminStatus,
                "Administrator access is required. Please sign in again.",
                true
            );

            return;
        }

        setStatus(
            element,
            error.message || fallbackMessage,
            true
        );
    }


    function isValidPoints(value) {

        return /^\d+(\.\d{1,2})?$/.test(value)
            && Number.isFinite(Number(value))
            && Number(value) > 0
            && Number(value) <= MAX_POINTS;
    }


    // ========================================
    // ADMINISTRATOR AUTHENTICATION
    // ========================================

    async function loadAdministrator() {

        const user = await API.me();

        if (user.role !== "ADMIN") {

            window.location.replace("/dashboard.html");

            return false;
        }

        adminFullName.textContent = user.fullName;
        adminEmail.textContent = user.email;

        administratorVerified = true;

        return true;
    }


    // ========================================
    // REGISTERED USERS
    // ========================================

    async function loadUsers() {

        users = await API.adminUsers();

        totalUsers.textContent = formatNumber(users.length);

        userSelect.replaceChildren();

        userSelect.appendChild(

            new Option(
                users.length > 0
                    ? "Select a registered user"
                    : "No registered users available",
                ""
            )

        );

        users.forEach((user) => {

            const label =
                `${user.fullName} — ${user.email}`;

            userSelect.appendChild(

                new Option(label, String(user.id))

            );

        });
    }


    // ========================================
    // ACTIVE LOYALTY PROVIDERS
    // ========================================

    async function loadProviders() {

        providers = await API.adminProviders();

        totalProviders.textContent = formatNumber(
            providers.length
        );

        providerSelect.replaceChildren();

        providerSelect.appendChild(

            new Option(
                providers.length > 0
                    ? "Select a loyalty provider"
                    : "No active providers available",
                ""
            )

        );

        providers.forEach((provider) => {

            providerSelect.appendChild(

                new Option(
                    provider.name,
                    String(provider.id)
                )

            );

        });
    }


    // ========================================
    // ALLOCATION HISTORY
    // ========================================

    function renderAllocations(allocations) {

        allocationsList.replaceChildren();

        totalAllocations.textContent = formatNumber(
            allocations.length
        );

        if (allocations.length === 0) {

            showEmptyState(
                allocationsList,
                "No point allocations have been recorded yet."
            );

            return;
        }

        const list = createElement(
            "ul",
            "admin-allocation-list"
        );

        allocations.forEach((allocation) => {

            const item = createElement(
                "li",
                "admin-allocation-item"
            );

            const details = createElement(
                "div",
                "admin-allocation-details"
            );

            details.append(

                createElement(
                    "strong",
                    "admin-allocation-user",
                    allocation.user
                ),

                createElement(
                    "span",
                    "admin-allocation-provider",
                    allocation.provider
                ),

                createElement(
                    "p",
                    "admin-allocation-reason",
                    allocation.reason
                ),

                createElement(
                    "span",
                    "admin-allocation-meta",
                    `Allocated by: ${allocation.administrator}`
                ),

                createElement(
                    "span",
                    "admin-allocation-meta",
                    formatDate(allocation.createdAt)
                ),

                createElement(
                    "span",
                    "admin-allocation-meta",
                    `Allocation #${allocation.id}`
                )

            );

            const amount = createElement(

                "strong",

                "admin-allocation-amount",

                `+${formatNumber(allocation.points)} pts`

            );

            item.append(details, amount);

            list.appendChild(item);

        });

        allocationsList.appendChild(list);
    }


    async function loadAllocations() {

        setStatus(
            historyStatus,
            "Loading allocation history..."
        );

        try {

            const allocations = await API.adminAllocations();

            renderAllocations(allocations);

            setStatus(historyStatus, "");

        } catch (error) {

            totalAllocations.textContent = "—";

            showEmptyState(
                allocationsList,
                "Allocation history is currently unavailable."
            );

            handleError(
                historyStatus,
                error,
                "Unable to load allocation history."
            );
        }
    }


    // ========================================
    // FORM AND ACTION CONTROLS
    // ========================================

    function updateActionControls() {

        const canAllocate =
            administratorVerified
            && allocationDataReady
            && !operationInProgress
            && users.length > 0
            && providers.length > 0;

        userSelect.disabled = !canAllocate;
        providerSelect.disabled = !canAllocate;
        pointsInput.disabled = !canAllocate;
        reasonInput.disabled = !canAllocate;
        allocationButton.disabled = !canAllocate;

        refreshButton.disabled =
            !administratorVerified || operationInProgress;

        logoutButton.disabled = operationInProgress;
    }


    // ========================================
    // LOYALTY POINT ALLOCATION
    // ========================================

    allocationForm.addEventListener("submit", async (event) => {

        event.preventDefault();

        if (operationInProgress
            || !administratorVerified
            || !allocationDataReady) {

            return;
        }

        const userId = Number(userSelect.value);
        const providerId = Number(providerSelect.value);

        const points = Number(pointsInput.value);
        const reason = reasonInput.value.trim();

        const selectedUser = users.find(

            user => Number(user.id) === userId

        );

        const selectedProvider = providers.find(

            provider => Number(provider.id) === providerId

        );


        // Validate the selected user.

        if (!selectedUser) {

            setStatus(
                allocationStatus,
                "Please select a registered user.",
                true
            );

            return;
        }


        // Validate the selected provider.

        if (!selectedProvider) {

            setStatus(
                allocationStatus,
                "Please select an active loyalty provider.",
                true
            );

            return;
        }


        // Validate the point amount.

        if (!isValidPoints(pointsInput.value)) {

            setStatus(
                allocationStatus,
                "Please enter a valid positive amount with up to "
                + "two decimal places.",
                true
            );

            return;
        }


        // Validate the allocation reason.

        if (reason.length === 0 || reason.length > 500) {

            setStatus(
                allocationStatus,
                "Please provide a reason of up to 500 characters.",
                true
            );

            return;
        }


        // Confirm the allocation before submission.

        const confirmed = window.confirm(

            `Allocate ${formatNumber(points)} loyalty points?\n\n`
            + `User: ${selectedUser.fullName}\n`
            + `Email: ${selectedUser.email}\n`
            + `Provider: ${selectedProvider.name}\n`
            + `Reason: ${reason}`

        );

        if (!confirmed) {
            return;
        }


        // Prevent simultaneous submissions.

        operationInProgress = true;

        updateActionControls();

        setStatus(
            allocationStatus,
            "Allocating loyalty points..."
        );

        try {

            const allocation = await API.allocatePoints(
                userId,
                providerId,
                points,
                reason
            );

            allocationForm.reset();

            setStatus(

                allocationStatus,

                `${formatNumber(allocation.points)} loyalty points `
                + `successfully allocated to ${allocation.user}.`

            );

            await loadAllocations();

        } catch (error) {

            handleError(
                allocationStatus,
                error,
                "Unable to allocate loyalty points."
            );

        } finally {

            operationInProgress = false;

            updateActionControls();

        }

    });


    // ========================================
    // REFRESH ALLOCATION HISTORY
    // ========================================

    refreshButton.addEventListener("click", async () => {

        if (operationInProgress || !administratorVerified) {
            return;
        }

        operationInProgress = true;

        updateActionControls();

        try {

            await loadAllocations();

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

        setStatus(adminStatus, "Signing out...");

        try {

            await API.logout();

            window.location.replace("/login.html");

        } catch (error) {

            operationInProgress = false;

            updateActionControls();

            handleError(
                adminStatus,
                error,
                "Unable to log out. Please try again."
            );

        }

    });


    // ========================================
    // INITIALISE ADMIN PROFILE
    // ========================================

    async function initialiseAdminProfile() {

        operationInProgress = true;

        updateActionControls();

        setStatus(
            adminStatus,
            "Checking administrator session..."
        );

        try {

            const authorised = await loadAdministrator();

            if (!authorised) {
                return;
            }

            setStatus(
                adminStatus,
                "Loading administrative information..."
            );

            await loadUsers();

            await loadProviders();

            allocationDataReady = true;

            await loadAllocations();

            if (administratorVerified) {

                setStatus(adminStatus, "");

            }

        } catch (error) {

            allocationDataReady = false;

            handleError(
                adminStatus,
                error,
                "Unable to initialise the admin profile."
            );

        } finally {

            operationInProgress = false;

            updateActionControls();

        }
    }


    initialiseAdminProfile();

});
