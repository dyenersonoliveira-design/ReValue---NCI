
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
public class CreditRedemptionService {

    private final CreditBatchRepository creditBatchRepository;
    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;
    private final CreditExpirationService creditExpirationService;

    public CreditRedemptionService(
            CreditBatchRepository creditBatchRepository,
            TransactionRepository transactionRepository,
            WalletRepository walletRepository,
            CreditExpirationService creditExpirationService) {

        this.creditBatchRepository = creditBatchRepository;
        this.transactionRepository = transactionRepository;
        this.walletRepository = walletRepository;
        this.creditExpirationService = creditExpirationService;
    }

    @Transactional
    public Transaction redeemCredits(Long userId, BigDecimal amount) {

        // Validate input
        if (userId == null) {
            throw new IllegalArgumentException(
                    "User ID cannot be null."
            );
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Redemption amount must be greater than zero."
            );
        }

        if (amount.scale() > 2) {
            throw new IllegalArgumentException(
                    "Redemption amount cannot have more than two decimal places."
            );
        }

        // Expire outdated credits and acquire the wallet lock
        creditExpirationService.expireCredits(userId);

        // Retrieve the wallet already locked by the expiration service
        Wallet wallet = walletRepository
                .findByUserId(userId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Wallet not found."
                ));

        // Validate stored wallet balance
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException(
                    "Insufficient ReValue Credits."
            );
        }

        LocalDateTime now = LocalDateTime.now();

        // Retrieve valid batches using FEFO
        List<CreditBatch> batches = creditBatchRepository
                .findByWalletIdAndExpiresAtAfterOrderByExpiresAtAsc(
                        wallet.getId(),
                        now
                );

        // Calculate the total available credits
        BigDecimal availableCredits = batches.stream()
                .map(CreditBatch::getRemainingAmount)
                .filter(balance -> balance.compareTo(BigDecimal.ZERO) > 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Validate active credits before modifying any batch
        if (availableCredits.compareTo(amount) < 0) {
            throw new IllegalStateException(
                    "Insufficient active credit batches."
            );
        }

        BigDecimal remainingToRedeem = amount;

        // Deduct credits from the earliest expiring batches
        for (CreditBatch batch : batches) {

            if (remainingToRedeem.compareTo(BigDecimal.ZERO) == 0) {
                break;
            }

            BigDecimal available = batch.getRemainingAmount();

            if (available.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            BigDecimal deduction = available.min(remainingToRedeem);

            batch.setRemainingAmount(
                    available.subtract(deduction)
            );

            creditBatchRepository.save(batch);

            remainingToRedeem = remainingToRedeem.subtract(deduction);
        }

        // Defensive consistency validation
        if (remainingToRedeem.compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalStateException(
                    "Credit redemption could not be completed."
            );
        }

        // Update wallet balance
        wallet.setBalance(
                wallet.getBalance().subtract(amount)
        );

        walletRepository.save(wallet);

        // Record redemption transaction
        Transaction transaction = new Transaction(
                wallet,
                "REDEMPTION",
                amount.negate()
        );

        return transactionRepository.save(transaction);
    }
}
