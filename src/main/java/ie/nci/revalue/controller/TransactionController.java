package ie.nci.revalue.controller;

import ie.nci.revalue.entity.Transaction;
import ie.nci.revalue.entity.User;
import ie.nci.revalue.service.AuthService;
import ie.nci.revalue.service.TransactionHistoryService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionHistoryService transactionHistoryService;
    private final AuthService authService;

    public TransactionController(
            TransactionHistoryService transactionHistoryService,
            AuthService authService) {

        this.transactionHistoryService = transactionHistoryService;
        this.authService = authService;
    }

    // Response data for a single transaction
    public record TransactionResponse(
            Long transactionId,
            String type,
            BigDecimal amount,
            LocalDateTime createdAt
    ) {}

    // Convert a Transaction entity into a response DTO
    private TransactionResponse toResponse(Transaction transaction) {

        return new TransactionResponse(
                transaction.getId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getCreatedAt()
        );
    }

    // Retrieve all transactions for the authenticated user
    @GetMapping
    public ResponseEntity<List<TransactionResponse>> getHistory(
            Authentication authentication) {

        User user = authService.getAuthenticatedUser(
                authentication.getName()
        );

        List<TransactionResponse> history = transactionHistoryService
                .getTransactionHistory(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(history);
    }

    // Retrieve authenticated user's transactions filtered by type
    @GetMapping("/type/{type}")
    public ResponseEntity<List<TransactionResponse>> getHistoryByType(
            @PathVariable String type,
            Authentication authentication) {

        User user = authService.getAuthenticatedUser(
                authentication.getName()
        );

        List<TransactionResponse> history = transactionHistoryService
                .getTransactionsByType(user.getId(), type)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(history);
    }
}
