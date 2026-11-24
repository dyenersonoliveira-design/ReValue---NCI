
package ie.nci.revalue.repository;

import ie.nci.revalue.entity.CreditBatch;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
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

    List<CreditBatch>
    findByWalletIdAndExpiresAtLessThanEqualAndRemainingAmountGreaterThan(
            Long walletId,
            LocalDateTime currentDate,
            BigDecimal minimumAmount
    );

    // Identify users with unprocessed expired credits
    @Query("""
            SELECT DISTINCT cb.wallet.user.id
            FROM CreditBatch cb
            WHERE cb.expiresAt <= :currentDate
            AND cb.remainingAmount > 0
            """)
    List<Long> findUserIdsWithExpiredCredits(
            @Param("currentDate") LocalDateTime currentDate
    );
}
