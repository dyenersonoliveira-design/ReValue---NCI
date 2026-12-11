package ie.nci.revalue.dto;

import java.math.BigDecimal;

// Request DTO for administrative point allocation
public record PointAllocationRequest(
        Long userId,
        Long providerId,
        BigDecimal points,
        String reason
) {
}
