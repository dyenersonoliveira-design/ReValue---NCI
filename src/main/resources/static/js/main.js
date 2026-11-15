
/**
 * ReValue - Main JavaScript
 *
 * Handles shared website interactions:
 * - Mobile navigation
 * - Navigation accessibility
 * - Closing the menu after navigation
 */


// ========================================
// MOBILE NAVIGATION
// ========================================

const menuButton = document.getElementById("nav-hamburger");
const navLinks = document.getElementById("nav-links");


// Initialise navigation only when both
// elements are available on the page.
if (menuButton && navLinks) {

    /**
     * Updates the navigation menu state.
     *
     * @param {boolean} isOpen
     */
    function setMenuState(isOpen) {

        navLinks.classList.toggle("is-open", isOpen);

        menuButton.setAttribute(
            "aria-expanded",
            String(isOpen)
        );

    }


    // ====================================
    // TOGGLE MOBILE MENU
    // ====================================

    menuButton.addEventListener("click", () => {

        const isOpen = navLinks.classList.contains("is-open");

        setMenuState(!isOpen);

    });


    // ====================================
    // CLOSE MENU AFTER NAVIGATION
    // ====================================

    const navigationLinks = navLinks.querySelectorAll("a");

    navigationLinks.forEach((link) => {

        link.addEventListener("click", () => {

            setMenuState(false);

        });

    });


    // ====================================
    // CLOSE MENU WITH ESCAPE KEY
    // ====================================

    document.addEventListener("keydown", (event) => {

        if (event.key === "Escape") {

            const isOpen = navLinks.classList.contains("is-open");

            if (isOpen) {

                setMenuState(false);

                menuButton.focus();

            }

        }

    });

}
