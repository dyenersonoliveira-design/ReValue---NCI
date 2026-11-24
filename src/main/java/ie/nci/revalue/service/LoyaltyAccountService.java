
package ie.nci.revalue.service;

import ie.nci.revalue.dto.LoyaltyAccountDTO;
import ie.nci.revalue.entity.LoyaltyAccount;
import ie.nci.revalue.entity.LoyaltyProvider;
import ie.nci.revalue.repository.LoyaltyAccountRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class LoyaltyAccountService {

    private final LoyaltyAccountRepository loyaltyAccountRepository;

    public LoyaltyAccountService(
            LoyaltyAccountRepository loyaltyAccountRepository) {

        this.loyaltyAccountRepository = loyaltyAccountRepository;
    }

    // Retrieve loyalty accounts belonging to a specific user
    @Transactional(readOnly = true)
    public List<LoyaltyAccountDTO> getLoyaltyAccounts(Long userId) {

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException(
                    "User ID must be a positive number."
            );
        }

        return loyaltyAccountRepository
                .findAllByUserIdWithProvider(userId)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    // Convert entity into a safe API response
    private LoyaltyAccountDTO toDTO(LoyaltyAccount account) {

        LoyaltyProvider provider = account.getProvider();

        BigDecimal estimatedCredits = calculateEstimatedCredits(
                account.getPointsBalance(),
                provider
        );

        return new LoyaltyAccountDTO(
                account.getId(),
                provider.getId(),
                provider.getName(),
                provider.getDescription(),
                account.getPointsBalance(),
                provider.getConversionRate(),
                estimatedCredits,
                provider.isActive()
        );
    }

    // Calculate the estimated conversion value
    private BigDecimal calculateEstimatedCredits(
            BigDecimal points,
            LoyaltyProvider provider) {

        BigDecimal rate = provider.getConversionRate();

        if (!provider.isActive()
                || rate == null
                || rate.signum() <= 0) {

            return BigDecimal.ZERO.setScale(2);
        }

        return points.multiply(rate)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
