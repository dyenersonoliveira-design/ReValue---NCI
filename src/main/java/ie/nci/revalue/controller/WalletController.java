
package ie.nci.revalue.controller;

import ie.nci.revalue.entity.User;
import ie.nci.revalue.service.AuthService;
import ie.nci.revalue.service.WalletDashboardService;
import ie.nci.revalue.service.WalletDashboardService.WalletDashboard;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletDashboardService walletDashboardService;
    private final AuthService authService;

    public WalletController(
            WalletDashboardService walletDashboardService,
            AuthService authService) {

        this.walletDashboardService = walletDashboardService;
        this.authService = authService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<WalletDashboard> getDashboard(
            Authentication authentication) {

        // Identify the authenticated user
        User user = authService.getAuthenticatedUser(
                authentication.getName()
        );

        // Retrieve the authenticated user's wallet dashboard
        WalletDashboard dashboard =
                walletDashboardService.getDashboard(user.getId());

        return ResponseEntity.ok(dashboard);
    }
}
