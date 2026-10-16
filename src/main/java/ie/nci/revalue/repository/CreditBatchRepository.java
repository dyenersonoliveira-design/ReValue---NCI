package ie.nci.revalue.repository;

import ie.nci.revalue.entity.CreditBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface CreditBatchRepository
        extends JpaRepository<CreditBatch, Long> {

    // Find all credit batches belonging to a wallet
    List<CreditBatch> findByWalletId(Long walletId);

    // Find non-expired batches ordered by expiration date
    List<CreditBatch>
    findByWalletIdAndExpiresAtAfterOrderByExpiresAtAsc(
            Long walletId,
            LocalDateTime currentDate
    );

    // Find batches expiring within a specified period
    List<CreditBatch>
    findByWalletIdAndExpiresAtBetweenOrderByExpiresAtAsc(
            Long walletId,
            LocalDateTime startDate,
            LocalDateTime endDate
    );
}