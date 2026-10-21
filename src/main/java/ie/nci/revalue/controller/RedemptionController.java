package ie.nci.revalue.controller;

import ie.nci.revalue.entity.Transaction;
import ie.nci.revalue.service.CreditRedemptionService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/redemptions")
public class RedemptionController {

    private final CreditRedemptionService creditRedemptionService;

    public RedemptionController(
            CreditRedemptionService creditRedemptionService) {

        this.creditRedemptionService = creditRedemptionService;
    }

    // Request received from the frontend
    public record RedemptionRequest(
            Long userId,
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
            @RequestBody RedemptionRequest request) {

        Transaction transaction = creditRedemptionService.redeemCredits(
                request.userId(),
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