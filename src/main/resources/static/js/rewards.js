
/**
 * ReValue — Explore Rewards
 */

document.addEventListener("DOMContentLoaded", () => {

    /* =====================================
       01 — LOYALTY PROGRAMMES CATALOGUE
    ===================================== */

    const catalogue = {

        convert: [

            {
                name: "Tesco",
                programme: "Clubcard",
                category: "Retail",
                url: "https://www.tesco.ie/",
                logo: "tesco.svg"
            },

            {
                name: "Dunnes Stores",
                programme: "VALUEclub",
                category: "Retail",
                url: "https://www.dunnesstores.com/",
                logo: "dunnes-stores.svg"
            },

            {
                name: "SuperValu",
                programme: "Real Rewards",
                category: "Retail",
                url: "https://supervalu.ie/",
                logo: "supervalu.svg"
            },

            {
                name: "Boots",
                programme: "Advantage Card",
                category: "Health & Beauty",
                url: "https://www.boots.ie/advantage-card",
                logo: "boots.svg"
            },

            {
                name: "Aer Lingus",
                programme: "AerClub",
                category: "Travel",
                url: "https://www.aerlingus.com/",
                logo: "aer-lingus.svg"
            },

            {
                name: "Starbucks",
                programme: "Starbucks Rewards",
                category: "Food & Drink",
                url: "https://www.starbucks.ie/",
                logo: "starbucks.svg"
            },

            {
                name: "Costa Coffee",
                programme: "Costa Club",
                category: "Food & Drink",
                url: "https://www.costacoffee.ie/",
                logo: "costa-coffee.svg"
            },

            {
                name: "Circle K",
                programme: "Extra",
                category: "Fuel",
                url: "https://www.circlek.ie/",
                logo: "circle-k.svg"
            },

            {
                name: "IKEA",
                programme: "IKEA Family",
                category: "Home & Living",
                url: "https://www.ikea.com/ie/en/ikea-family/",
                logo: "ikea.svg"
            },

            {
                name: "McDonald's",
                programme: "MyMcDonald's Rewards",
                category: "Food & Drink",
                url: "https://www.mcdonalds.com/ie/en-ie.html",
                logo: "mcdonald-s.svg"
            },

            {
                name: "H&M",
                programme: "H&M Membership",
                category: "Fashion",
                url: "https://www2.hm.com/en_ie/index.html",
                logo: "h-m.svg"
            },

            {
                name: "British Airways",
                programme: "The British Airways Club",
                category: "Travel",
                url: "https://www.britishairways.com/",
                logo: "british-airways.svg"
            }

        ],

        /* =================================
           02 — REDEMPTION DESTINATIONS
        ================================= */

        spend: [

            {
                name: "Amazon",
                programme: "Illustrative redemption option",
                category: "Retail",
                url: "https://www.amazon.ie/",
                logo: "amazon.svg"
            },

            {
                name: "Penneys",
                programme: "Illustrative redemption option",
                category: "Fashion",
                url: "https://www.primark.com/en-ie",
                logo: "penneys.svg"
            },

            {
                name: "IKEA",
                programme: "Illustrative redemption option",
                category: "Home & Living",
                url: "https://www.ikea.com/ie/en/",
                logo: "ikea.svg"
            },

            {
                name: "Just Eat",
                programme: "Illustrative redemption option",
                category: "Food & Drink",
                url: "https://www.just-eat.ie/",
                logo: "just-eat.svg"
            },

            {
                name: "Deliveroo",
                programme: "Illustrative redemption option",
                category: "Food & Drink",
                url: "https://deliveroo.ie/",
                logo: "deliveroo.svg"
            },

            {
                name: "Airbnb",
                programme: "Illustrative redemption option",
                category: "Travel",
                url: "https://www.airbnb.ie/",
                logo: "airbnb.svg"
            },

            {
                name: "Nike",
                programme: "Illustrative redemption option",
                category: "Fashion",
                url: "https://www.nike.com/ie/",
                logo: "nike.svg"
            },

            {
                name: "Currys",
                programme: "Illustrative redemption option",
                category: "Technology",
                url: "https://www.currys.ie/",
                logo: "currys.svg"
            },

            {
                name: "Ticketmaster",
                programme: "Illustrative redemption option",
                category: "Entertainment",
                url: "https://www.ticketmaster.ie/",
                logo: "ticketmaster.svg"
            },

            {
                name: "Zara",
                programme: "Illustrative redemption option",
                category: "Fashion",
                url: "https://www.zara.com/ie/",
                logo: "zara.svg"
            },

            {
                name: "Tesco",
                programme: "Illustrative redemption option",
                category: "Retail",
                url: "https://www.tesco.ie/",
                logo: "tesco.svg"
            },

            {
                name: "Apple",
                programme: "Illustrative redemption option",
                category: "Technology",
                url: "https://www.apple.com/ie/",
                logo: "apple.svg"
            }

        ]

    };

    /* =====================================
       03 — DOM ELEMENTS
    ===================================== */

    const grid =
        document.getElementById("rewards-grid");

    const search =
        document.getElementById("rewards-search");

    const category =
        document.getElementById("rewards-category");

    const status =
        document.getElementById("rewards-status");

    const buttons =
        document.querySelectorAll(".rewards-modes button");

    // Prevent execution on unrelated pages.

    if (!grid || !search || !category || !status) {
        return;
    }

    // Default catalogue mode.

    let mode = "convert";

    /* =====================================
       04 — UPDATE CATEGORY OPTIONS
    ===================================== */

    function updateCategories() {

        category.replaceChildren(
            new Option("All categories", "All")
        );

        const categories = [
            ...new Set(
                catalogue[mode].map(item => item.category)
            )
        ].sort();

        categories.forEach(value => {

            category.add(
                new Option(value, value)
            );

        });

    }

    /* =====================================
       05 — CREATE SAFE HTML ELEMENTS
    ===================================== */

    function element(tag, className, text) {

        const node = document.createElement(tag);

        node.className = className;

        if (text !== undefined) {

            node.textContent = text;

        }

        return node;

    }

    /* =====================================
       06 — CREATE REWARD CARD
    ===================================== */

    function createCard(item) {

        const card = element(
            "article",
            "rewards-card"
        );

        // Brand name remains visible if no logo exists.

        const brand = element(
            "div",
            "rewards-brand",
            item.name
        );

        // Category label.

        const tag = element(
            "p",
            "rewards-tag",
            item.category
        );

        // Company name.

        const name = element(
            "h3",
            "rewards-name",
            item.name
        );

        // Programme name.

        const programme = element(
            "p",
            "rewards-programme",
            item.programme
        );

        // Description depends on the selected mode.

        const descriptionText = mode === "convert"

            ? "Discover this loyalty programme and explore how eligible points could be converted within the ReValue prototype."

            : "Explore this brand as a potential destination for ReValue Credits. Redemption is illustrative.";

        const description = element(
            "p",
            "rewards-description",
            descriptionText
        );

        // External website link.

        const linkText = mode === "convert"

            ? "Explore programme ↗"

            : "Visit website ↗";

        const link = element(
            "a",
            "rewards-link",
            linkText
        );

        link.href = item.url;

        link.target = "_blank";

        link.rel = "noopener noreferrer";

        link.setAttribute(
            "aria-label",
            linkText + " — " + item.name +
            " (opens in a new tab)"
        );

        // Assemble the complete card.

        card.append(
            brand,
            tag,
            name,
            programme,
            description,
            link
        );

        return card;

    }

    /* =====================================
       07 — RENDER AND FILTER CARDS
    ===================================== */

    function render() {

        const query =
            search.value.trim().toLowerCase();

        const selectedCategory =
            category.value;

        const items = catalogue[mode].filter(item => {

            const matchesCategory =

                selectedCategory === "All" ||

                item.category === selectedCategory;

            const searchableText = [

                item.name,
                item.programme,
                item.category

            ].join(" ").toLowerCase();

            const matchesSearch =
                searchableText.includes(query);

            return matchesCategory && matchesSearch;

        });

        // Remove previous results and render new cards.

        grid.replaceChildren(
            ...items.map(createCard)
        );

        // Update accessible results status.

        if (items.length === 0) {

            status.textContent =
                "No matching programmes found.";

        } else {

            status.textContent =

                `${items.length} ${
                    items.length === 1
                        ? "result"
                        : "results"
                }`;

        }

    }

    /* =====================================
       08 — SWITCH REWARD MODE
    ===================================== */

    buttons.forEach(button => {

        button.addEventListener("click", () => {

            const selectedMode =
                button.dataset.mode;

            if (!catalogue[selectedMode]) {
                return;
            }

            mode = selectedMode;

            // Update accessibility and visual state.

            buttons.forEach(currentButton => {

                currentButton.setAttribute(

                    "aria-pressed",

                    String(currentButton === button)

                );

            });

            // Reset search when switching modes.

            search.value = "";

            // Refresh category options and cards.

            updateCategories();

            render();

        });

    });

    /* =====================================
       09 — SEARCH AND FILTER EVENTS
    ===================================== */

    search.addEventListener(
        "input",
        render
    );

    category.addEventListener(
        "change",
        render
    );

    /* =====================================
       10 — INITIALISE CATALOGUE
    ===================================== */

    updateCategories();

    render();

});
