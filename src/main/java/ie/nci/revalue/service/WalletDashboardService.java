package ie.nci.revalue.service;

import ie.nci.revalue.entity.CreditBatch;
import ie.nci.revalue.entity.Transaction;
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
    private final CreditExpirationService creditExpirationService;

    public WalletDashboardService(
            WalletRepository walletRepository,
            CreditBatchRepository creditBatchRepository,
            TransactionRepository transactionRepository,
            CreditExpirationService creditExpirationService) {

        this.walletRepository = walletRepository;
        this.creditBatchRepository = creditBatchRepository;
        this.transactionRepository = transactionRepository;
        this.creditExpirationService = creditExpirationService;
    }

    @Transactional
    public WalletDashboard getDashboard(Long userId) {

        if (userId == null) {
            throw new IllegalArgumentException(
                    "User ID cannot be null."
            );
        }

        // Process expired credits before calculating the dashboard
        creditExpirationService.expireCredits(userId);

        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Wallet not found."
                ));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextSevenDays = now.plusDays(7);

        // Find credits expiring in the next 7 days
        List<CreditBatch> expiringBatches = creditBatchRepository
                .findByWalletIdAndExpiresAtBetweenOrderByExpiresAtAsc(
                        wallet.getId(),
                        now,
                        nextSevenDays
                );

        BigDecimal expiringCredits = expiringBatches.stream()
                .map(CreditBatch::getRemainingAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Retrieve the 5 most recent transactions
        List<Transaction> recentTransactions =
                transactionRepository
                        .findByWalletIdOrderByCreatedAtDesc(wallet.getId())
                        .stream()
                        .limit(5)
                        .toList();

        return new WalletDashboard(
                wallet.getBalance(),
                expiringCredits,
                recentTransactions
        );
    }

    public record WalletDashboard(
            BigDecimal availableBalance,
            BigDecimal expiringCredits,
            List<Transaction> recentTransactions
    ) {}
}