package ie.nci.revalue.controller;

import ie.nci.revalue.entity.LoyaltyProvider;
import ie.nci.revalue.repository.LoyaltyProviderRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/providers")
public class LoyaltyProviderController {

    private final LoyaltyProviderRepository loyaltyProviderRepository;

    public LoyaltyProviderController(
            LoyaltyProviderRepository loyaltyProviderRepository) {

        this.loyaltyProviderRepository = loyaltyProviderRepository;
    }

    // Data returned to the frontend
    public record ProviderResponse(
            Long id,
            String name,
            String description,
            BigDecimal conversionRate,
            boolean active
    ) {}

    // Convert a provider entity into a response DTO
    private ProviderResponse toResponse(LoyaltyProvider provider) {

        return new ProviderResponse(
                provider.getId(),
                provider.getName(),
                provider.getDescription(),
                provider.getConversionRate(),
                provider.isActive()
        );
    }

    // List all active loyalty providers
    @GetMapping
    public ResponseEntity<List<ProviderResponse>> getActiveProviders() {

        List<ProviderResponse> providers = loyaltyProviderRepository
                .findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(providers);
    }

    // Retrieve one active provider by ID
    @GetMapping("/{id}")
    public ResponseEntity<ProviderResponse> getProviderById(
            @PathVariable Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Provider ID must be a positive number."
            );
        }

        LoyaltyProvider provider = loyaltyProviderRepository
                .findById(id)
                .filter(LoyaltyProvider::isActive)
                .orElseThrow(() -> new NoSuchElementException(
                        "Loyalty provider not found."
                ));

        return ResponseEntity.ok(toResponse(provider));
    }
}
