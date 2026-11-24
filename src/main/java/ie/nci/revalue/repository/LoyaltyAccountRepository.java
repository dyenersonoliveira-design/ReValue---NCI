package ie.nci.revalue.repository;

import ie.nci.revalue.entity.LoyaltyAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LoyaltyAccountRepository
        extends JpaRepository<LoyaltyAccount, Long> {

    List<LoyaltyAccount> findByUserId(Long userId);

    Optional<LoyaltyAccount> findByUserIdAndProviderId(
            Long userId,
            Long providerId
    );

    boolean existsByUserIdAndProviderId(
            Long userId,
            Long providerId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT la
            FROM LoyaltyAccount la
            WHERE la.user.id = :userId
            AND la.provider.id = :providerId
            """)
    Optional<LoyaltyAccount> findByUserIdAndProviderIdForUpdate(
            @Param("userId") Long userId,
            @Param("providerId") Long providerId
    );

    @Query("""
        SELECT la
        FROM LoyaltyAccount la
        JOIN FETCH la.provider
        WHERE la.user.id = :userId
        ORDER BY la.provider.name ASC, la.id ASC
        """)
    List<LoyaltyAccount> findAllByUserIdWithProvider(
            @Param("userId") Long userId
    );

}