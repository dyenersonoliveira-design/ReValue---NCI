package ie.nci.revalue.controller;

import ie.nci.revalue.entity.Transaction;
import ie.nci.revalue.entity.User;
import ie.nci.revalue.service.AuthService;
import ie.nci.revalue.service.ConversionService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/conversions")
public class ConversionController {

    private final ConversionService conversionService;
    private final AuthService authService;

    public ConversionController(
            ConversionService conversionService,
            AuthService authService) {

        this.conversionService = conversionService;
        this.authService = authService;
    }

    // Data received from the frontend
    public record ConversionRequest(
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
            @RequestBody ConversionRequest request,
            Authentication authentication) {

        // Retrieve the authenticated user
        User user = authService.getAuthenticatedUser(
                authentication.getName()
        );

        // Convert points for the authenticated user's wallet
        Transaction transaction = conversionService.convertPoints(
                user.getId(),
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
