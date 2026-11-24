
package ie.nci.revalue.dto;

import java.math.BigDecimal;

public record LoyaltyAccountDTO(

        Long accountId,
        Long providerId,
        String providerName,
        String providerDescription,
        BigDecimal pointsBalance,
        BigDecimal conversionRate,
        BigDecimal estimatedCredits,
        boolean active

) {
}
