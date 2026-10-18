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
public class CreditExpirationService {

    private final CreditBatchRepository creditBatchRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    public CreditExpirationService(
            CreditBatchRepository creditBatchRepository,
            WalletRepository walletRepository,
            TransactionRepository transactionRepository) {

        this.creditBatchRepository = creditBatchRepository;
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public BigDecimal expireCredits(Long userId) {

        if (userId == null) {
            throw new IllegalArgumentException(
                    "User ID cannot be null."
            );
        }

        Wallet wallet = walletRepository
                .findByUserIdForUpdate(userId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Wallet not found."
                ));

        List<CreditBatch> batches =
                creditBatchRepository.findByWalletId(wallet.getId());

        BigDecimal totalExpired = BigDecimal.ZERO;
        LocalDateTime now = LocalDateTime.now();

        for (CreditBatch batch : batches) {

            if (!batch.getExpiresAt().isAfter(now)
                    && batch.getRemainingAmount()
                    .compareTo(BigDecimal.ZERO) > 0) {

                BigDecimal expiredAmount =
                        batch.getRemainingAmount();

                totalExpired = totalExpired.add(expiredAmount);

                batch.setRemainingAmount(BigDecimal.ZERO);

                creditBatchRepository.save(batch);
            }
        }

        if (totalExpired.compareTo(BigDecimal.ZERO) > 0) {

            BigDecimal newBalance =
                    wallet.getBalance().subtract(totalExpired);

            if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalStateException(
                        "Wallet balance is inconsistent with credit batches."
                );
            }

            wallet.setBalance(newBalance);

            walletRepository.save(wallet);

            Transaction transaction = new Transaction(
                    wallet,
                    "EXPIRATION",
                    totalExpired.negate()
            );

            transactionRepository.save(transaction);
        }

        return totalExpired;
    }
}