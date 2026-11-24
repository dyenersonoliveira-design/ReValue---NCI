
package ie.nci.revalue.service;

import ie.nci.revalue.dto.TransactionDTO;
import ie.nci.revalue.entity.CreditBatch;
import ie.nci.revalue.entity.Wallet;

import ie.nci.revalue.repository.CreditBatchRepository;
import ie.nci.revalue.repository.TransactionRepository;
import ie.nci.revalue.repository.WalletRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class WalletDashboardService {

    private final WalletRepository walletRepository;
    private final CreditBatchRepository creditBatchRepository;
    private final TransactionRepository transactionRepository;

    public WalletDashboardService(
            WalletRepository walletRepository,
            CreditBatchRepository creditBatchRepository,
            TransactionRepository transactionRepository) {

        this.walletRepository = walletRepository;
        this.creditBatchRepository = creditBatchRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public WalletDashboard getDashboard(Long userId) {

        if (userId == null) {
            throw new IllegalArgumentException(
                    "User ID cannot be null."
            );
        }

        // Retrieve the authenticated user's wallet
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Wallet not found."
                ));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextSevenDays = now.plusDays(7);

        // Retrieve valid credit batches
        List<CreditBatch> validBatches = creditBatchRepository
                .findByWalletIdAndExpiresAtAfterOrderByExpiresAtAsc(
                        wallet.getId(),
                        now
                );

        // Calculate the available balance
        BigDecimal availableBalance = validBatches.stream()
                .map(CreditBatch::getRemainingAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate credits expiring within the next seven days
        BigDecimal expiringCredits = validBatches.stream()
                .filter(batch ->
                        !batch.getExpiresAt().isAfter(nextSevenDays))
                .map(CreditBatch::getRemainingAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Retrieve and map the five most recent transactions
        List<TransactionDTO> recentTransactions =
                transactionRepository
                        .findTop5ByWalletIdOrderByCreatedAtDescIdDesc(
                                wallet.getId()
                        )
                        .stream()
                        .map(TransactionDTO::fromEntity)
                        .toList();

        return new WalletDashboard(
                availableBalance,
                expiringCredits,
                recentTransactions
        );
    }

    public record WalletDashboard(
            BigDecimal availableBalance,
            BigDecimal expiringCredits,
            List<TransactionDTO> recentTransactions
    ) {}
}
