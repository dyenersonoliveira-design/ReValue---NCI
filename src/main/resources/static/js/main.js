
/**
 * ReValue - Main JavaScript
 *
 * Handles shared website interactions:
 * - Mobile navigation
 * - Navigation accessibility
 * - Closing the menu after navigation
 * - Closing the menu when clicking outside
 * - Responsive navigation state
 */

const menuButton = document.getElementById("nav-hamburger");
const navLinks = document.getElementById("nav-links");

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

    // Toggle mobile navigation
    menuButton.addEventListener("click", () => {
        const isOpen = navLinks.classList.contains("is-open");
        setMenuState(!isOpen);
    });

    // Close menu after selecting a link
    navLinks.querySelectorAll("a").forEach((link) => {
        link.addEventListener("click", () => {
            setMenuState(false);
        });
    });

    // Close menu with Escape
    document.addEventListener("keydown", (event) => {
        if (
            event.key === "Escape" &&
            navLinks.classList.contains("is-open")
        ) {
            setMenuState(false);
            menuButton.focus();
        }
    });

    // Close menu when clicking outside
    document.addEventListener("click", (event) => {
        const clickedInsideMenu = navLinks.contains(event.target);
        const clickedMenuButton = menuButton.contains(event.target);

        if (!clickedInsideMenu && !clickedMenuButton) {
            setMenuState(false);
        }
    });

    // Reset mobile menu when switching to desktop
    window.addEventListener("resize", () => {
        if (window.innerWidth > 850) {
            setMenuState(false);
        }
    });
}
