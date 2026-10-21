package ie.nci.revalue.controller;

import ie.nci.revalue.entity.Transaction;
import ie.nci.revalue.service.TransactionHistoryService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionHistoryService transactionHistoryService;

    public TransactionController(
            TransactionHistoryService transactionHistoryService) {

        this.transactionHistoryService = transactionHistoryService;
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

    // Retrieve all transactions for a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TransactionResponse>> getHistory(
            @PathVariable Long userId) {

        List<TransactionResponse> history = transactionHistoryService
                .getTransactionHistory(userId)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(history);
    }

    // Retrieve transactions filtered by type
    @GetMapping("/user/{userId}/type/{type}")
    public ResponseEntity<List<TransactionResponse>> getHistoryByType(
            @PathVariable Long userId,
            @PathVariable String type) {

        List<TransactionResponse> history = transactionHistoryService
                .getTransactionsByType(userId, type)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(history);
    }
}