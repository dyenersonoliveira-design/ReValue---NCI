package ie.nci.revalue.controller;

import ie.nci.revalue.entity.Transaction;
import ie.nci.revalue.entity.User;
import ie.nci.revalue.service.AuthService;
import ie.nci.revalue.service.CreditRedemptionService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/redemptions")
public class RedemptionController {

    private final CreditRedemptionService creditRedemptionService;
    private final AuthService authService;

    public RedemptionController(
            CreditRedemptionService creditRedemptionService,
            AuthService authService) {

        this.creditRedemptionService = creditRedemptionService;
        this.authService = authService;
    }

    // Request received from the frontend
    public record RedemptionRequest(
            BigDecimal amount
    ) {}

    // Response returned after a successful redemption
    public record RedemptionResponse(
            Long transactionId,
            String type,
            BigDecimal amount,
            LocalDateTime createdAt,
            String message
    ) {}

    @PostMapping
    public ResponseEntity<RedemptionResponse> redeemCredits(
            @RequestBody RedemptionRequest request,
            Authentication authentication) {

        // Retrieve the authenticated user
        User user = authService.getAuthenticatedUser(
                authentication.getName()
        );

        // Redeem credits from the authenticated user's wallet
        Transaction transaction = creditRedemptionService.redeemCredits(
                user.getId(),
                request.amount()
        );

        RedemptionResponse response = new RedemptionResponse(
                transaction.getId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getCreatedAt(),
                "Credits redeemed successfully."
        );

        return ResponseEntity.ok(response);
    }
}
