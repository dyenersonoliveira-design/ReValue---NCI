
/**
 * ReValue — Explore Rewards
 * Displays active loyalty providers from the backend.
 */

document.addEventListener("DOMContentLoaded", () => {
    const providersList = document.getElementById("providers-list");
    const providersStatus = document.getElementById("providers-status");
    const refreshButton = document.getElementById("reload-providers");

    if (!providersList || !providersStatus) return;

    // Display loading, success or error messages.
    function showStatus(message, isError = false) {
        providersStatus.textContent = message;
        providersStatus.style.color = isError ? "#B42318" : "#064D43";
    }

    // Build a provider card without inserting unsafe HTML.
    function createProviderCard(provider) {
        const card = document.createElement("article");
        card.className = "editorial-card";

        const label = document.createElement("p");
        label.className = "section-label";
        label.textContent = "LOYALTY PROGRAMME";

        const title = document.createElement("h3");
        title.textContent = provider.name || "Unnamed provider";

        const description = document.createElement("p");
        description.textContent =
            provider.description || "No description available.";

        const rate = document.createElement("p");
        rate.textContent = provider.conversionRate != null
            ? `Conversion rate: ${provider.conversionRate}`
            : "Conversion rate unavailable";

        card.append(label, title, description, rate);
        return card;
    }

    // Retrieve active providers and render the cards.
    async function loadProviders() {
        providersList.replaceChildren();
        showStatus("Loading providers…");

        if (refreshButton) refreshButton.disabled = true;

        try {
            if (typeof API === "undefined" ||
                typeof API.providers !== "function") {
                throw new Error("Provider API is not configured.");
            }

            const providers = await API.providers();

            if (!Array.isArray(providers)) {
                throw new Error("Unexpected provider response format.");
            }

            if (providers.length === 0) {
                showStatus("No loyalty programmes are available yet.");
                return;
            }

            providers.forEach(provider => {
                providersList.appendChild(createProviderCard(provider));
            });

            showStatus(
                `${providers.length} loyalty programme(s) available.`
            );

        } catch (error) {
            console.error("Failed to load providers:", error);

            showStatus(
                "Unable to load providers. Please try again later.",
                true
            );
        } finally {
            if (refreshButton) refreshButton.disabled = false;
        }
    }

    if (refreshButton) {
        refreshButton.addEventListener("click", loadProviders);
    }

    loadProviders();
});
