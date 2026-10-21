package ie.nci.revalue.controller;

import ie.nci.revalue.entity.Transaction;
import ie.nci.revalue.service.ConversionService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/conversions")
public class ConversionController {

    private final ConversionService conversionService;

    public ConversionController(ConversionService conversionService) {
        this.conversionService = conversionService;
    }

    // Data received from the frontend
    public record ConversionRequest(
            Long userId,
            Long providerId,
            BigDecimal points
    ) {}

    // Data returned after a successful conversion
    public record ConversionResponse(
            Long transactionId,
            String type,
            BigDecimal credits,
            LocalDateTime createdAt,
            String message
    ) {}

    @PostMapping
    public ResponseEntity<ConversionResponse> convertPoints(
            @RequestBody ConversionRequest request) {

        Transaction transaction = conversionService.convertPoints(
                request.userId(),
                request.providerId(),
                request.points()
        );

        ConversionResponse response = new ConversionResponse(
                transaction.getId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getCreatedAt(),
                "Points converted successfully."
        );

        return ResponseEntity.ok(response);
    }
}