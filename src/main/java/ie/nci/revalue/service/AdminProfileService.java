
package ie.nci.revalue.service;

import ie.nci.revalue.dto.PointAllocationRequest;

import ie.nci.revalue.entity.User;
import ie.nci.revalue.entity.LoyaltyProvider;
import ie.nci.revalue.entity.LoyaltyAccount;
import ie.nci.revalue.entity.PointAllocation;

import ie.nci.revalue.repository.UserRepository;
import ie.nci.revalue.repository.LoyaltyProviderRepository;
import ie.nci.revalue.repository.LoyaltyAccountRepository;
import ie.nci.revalue.repository.PointAllocationRepository;
import ie.nci.revalue.repository.WalletRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminProfileService {

    private static final BigDecimal MAX_AMOUNT =
            new BigDecimal("9999999999999.99");

    private final UserRepository userRepository;
    private final LoyaltyProviderRepository loyaltyProviderRepository;
    private final LoyaltyAccountRepository loyaltyAccountRepository;
    private final PointAllocationRepository pointAllocationRepository;
    private final WalletRepository walletRepository;

    public AdminProfileService(
            UserRepository userRepository,
            LoyaltyProviderRepository loyaltyProviderRepository,
            LoyaltyAccountRepository loyaltyAccountRepository,
            PointAllocationRepository pointAllocationRepository,
            WalletRepository walletRepository) {

        this.userRepository = userRepository;
        this.loyaltyProviderRepository = loyaltyProviderRepository;
        this.loyaltyAccountRepository = loyaltyAccountRepository;
        this.pointAllocationRepository = pointAllocationRepository;
        this.walletRepository = walletRepository;
    }

    // Response DTOs

    public record UserResponse(
            Long id,
            String fullName,
            String email
    ) {}

    public record ProviderResponse(
            Long id,
            String name,
            BigDecimal conversionRate
    ) {}

    public record AllocationResponse(
            Long id,
            String administrator,
            String user,
            String provider,
            BigDecimal points,
            String reason,
            LocalDateTime createdAt
    ) {}

    // Verify the administrator's identity and role

    private User validateAdministrator(String email) {

        if (email == null || email.isBlank()) {
            throw new AccessDeniedException("Access denied.");
        }

        User administrator = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new AccessDeniedException("Access denied."));

        if (!"ADMIN".equals(administrator.getRole())) {
            throw new AccessDeniedException("Access denied.");
        }

        return administrator;
    }

    // Retrieve registered users

    @Transactional(readOnly = true)
    public List<UserResponse> getUsers(String adminEmail) {

        validateAdministrator(adminEmail);

        return userRepository
                .findByRoleOrderByFullNameAsc("USER")
                .stream()
                .map(user -> new UserResponse(
                        user.getId(),
                        user.getFullName(),
                        user.getEmail()
                ))
                .toList();
    }

    // Retrieve active loyalty providers

    @Transactional(readOnly = true)
    public List<ProviderResponse> getProviders(String adminEmail) {

        validateAdministrator(adminEmail);

        return loyaltyProviderRepository
                .findByActiveTrue()
                .stream()
                .map(provider -> new ProviderResponse(
                        provider.getId(),
                        provider.getName(),
                        provider.getConversionRate()
                ))
                .toList();
    }

    // Validate point allocation request

    private void validateRequest(PointAllocationRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Allocation request is required.");
        }

        if (request.userId() == null || request.userId() <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        if (request.providerId() == null
                || request.providerId() <= 0) {

            throw new IllegalArgumentException(
                    "Invalid loyalty provider ID.");
        }

        BigDecimal points = request.points();

        if (points == null
                || points.signum() <= 0
                || points.scale() > 2
                || points.compareTo(MAX_AMOUNT) > 0) {

            throw new IllegalArgumentException(
                    "Invalid loyalty points amount.");
        }

        if (request.reason() == null
                || request.reason().isBlank()
                || request.reason().strip().length() > 500) {

            throw new IllegalArgumentException(
                    "A valid allocation reason is required.");
        }
    }

    // Allocate loyalty points and record the audit history

    @Transactional
    public AllocationResponse allocatePoints(
            String adminEmail,
            PointAllocationRequest request) {

        User administrator = validateAdministrator(adminEmail);

        validateRequest(request);

        // Retrieve the selected user

        User user = userRepository
                .findById(request.userId())
                .orElseThrow(() -> new NoSuchElementException(
                        "User not found."));

        if (!"USER".equals(user.getRole())) {
            throw new IllegalArgumentException(
                    "Points can only be allocated to regular users.");
        }

        // Lock the wallet to maintain a consistent locking order
        // with the existing conversion service

        walletRepository
                .findByUserIdForUpdate(user.getId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Wallet not found."));

        // Retrieve and validate the loyalty provider

        LoyaltyProvider provider = loyaltyProviderRepository
                .findById(request.providerId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Loyalty provider not found."));

        if (!provider.isActive()) {
            throw new IllegalStateException(
                    "This loyalty provider is not active.");
        }

        // Retrieve and lock the existing loyalty account,
        // or create a new account if one does not exist

        LoyaltyAccount loyaltyAccount = loyaltyAccountRepository
                .findByUserIdAndProviderIdForUpdate(
                        user.getId(),
                        provider.getId()
                )
                .orElseGet(() -> new LoyaltyAccount(
                        user,
                        provider,
                        BigDecimal.ZERO
                ));

        // Validate the resulting points balance

        BigDecimal newBalance = loyaltyAccount
                .getPointsBalance()
                .add(request.points());

        if (newBalance.compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalStateException(
                    "Points balance exceeds the maximum permitted amount.");
        }

        // Update the loyalty account

        loyaltyAccount.addPoints(request.points());

        loyaltyAccountRepository.save(loyaltyAccount);

        // Record the administrative allocation

        PointAllocation allocation = new PointAllocation(
                administrator,
                user,
                provider,
                request.points(),
                request.reason().strip()
        );

        PointAllocation savedAllocation =
                pointAllocationRepository.save(allocation);

        return toAllocationResponse(savedAllocation);
    }

    // Retrieve the most recent administrative allocations

    @Transactional(readOnly = true)
    public List<AllocationResponse> getAllocations(String adminEmail) {

        validateAdministrator(adminEmail);

        return pointAllocationRepository
                .findTop50ByOrderByCreatedAtDesc()
                .stream()
                .map(this::toAllocationResponse)
                .toList();
    }

    // Convert the entity into a safe API response

    private AllocationResponse toAllocationResponse(
            PointAllocation allocation) {

        return new AllocationResponse(
                allocation.getId(),
                allocation.getAdministrator().getFullName(),
                allocation.getUser().getFullName(),
                allocation.getProvider().getName(),
                allocation.getPoints(),
                allocation.getReason(),
                allocation.getCreatedAt()
        );
    }
}
