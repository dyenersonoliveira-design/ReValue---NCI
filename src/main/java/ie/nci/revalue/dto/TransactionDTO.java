
package ie.nci.revalue.dto;

import ie.nci.revalue.entity.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionDTO(
        Long id,
        String type,
        BigDecimal amount,
        LocalDateTime createdAt
) {

    // Convert a Transaction entity into a DTO
    public static TransactionDTO fromEntity(
            Transaction transaction) {

        return new TransactionDTO(
                transaction.getId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getCreatedAt()
        );
    }
}
