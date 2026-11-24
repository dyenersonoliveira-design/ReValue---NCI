
package ie.nci.revalue.repository;

import ie.nci.revalue.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    List<Transaction> findByWalletIdOrderByCreatedAtDesc(
            Long walletId
    );

    List<Transaction> findByWalletIdAndType(
            Long walletId,
            String type
    );

    // Retrieve the five most recent wallet transactions
    List<Transaction> findTop5ByWalletIdOrderByCreatedAtDescIdDesc(
            Long walletId
    );

    List<Transaction> findByWalletIdOrderByCreatedAtDescIdDesc(
            Long walletId
    );

    List<Transaction> findByWalletIdAndTypeOrderByCreatedAtDescIdDesc(
            Long walletId,
            String type
    );
}
