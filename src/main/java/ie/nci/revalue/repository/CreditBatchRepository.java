package ie.nci.revalue.repository;

import ie.nci.revalue.entity.CreditBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface CreditBatchRepository
        extends JpaRepository<CreditBatch, Long> {

    List<CreditBatch> findByWalletId(Long walletId);

    List<CreditBatch>
    findByWalletIdAndExpiresAtAfterOrderByExpiresAtAsc(
            Long walletId,
            LocalDateTime currentDate
    );

    List<CreditBatch>
    findByWalletIdAndExpiresAtBetweenOrderByExpiresAtAsc(
            Long walletId,
            LocalDateTime startDate,
            LocalDateTime endDate
    );
}