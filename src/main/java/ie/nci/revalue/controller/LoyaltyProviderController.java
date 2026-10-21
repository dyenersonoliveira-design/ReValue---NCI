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

        LoyaltyProvider provider = loyaltyProviderRepository
                .findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Loyalty provider not found."
                ));

        if (!provider.isActive()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(toResponse(provider));
    }
}