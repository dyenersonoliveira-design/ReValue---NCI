package ie.nci.revalue.controller;

import ie.nci.revalue.service.WalletDashboardService;
import ie.nci.revalue.service.WalletDashboardService.WalletDashboard;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletDashboardService walletDashboardService;

    public WalletController(
            WalletDashboardService walletDashboardService) {

        this.walletDashboardService = walletDashboardService;
    }

    @GetMapping("/dashboard/{userId}")
    public ResponseEntity<WalletDashboard> getDashboard(
            @PathVariable Long userId) {

        WalletDashboard dashboard =
                walletDashboardService.getDashboard(userId);

        return ResponseEntity.ok(dashboard);
    }
}