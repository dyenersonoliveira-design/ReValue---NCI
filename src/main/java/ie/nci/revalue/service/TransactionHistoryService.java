
package ie.nci.revalue.service;

import ie.nci.revalue.entity.Transaction;
import ie.nci.revalue.entity.Wallet;

import ie.nci.revalue.repository.TransactionRepository;
import ie.nci.revalue.repository.WalletRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.NoSuchElementException;

@Service
public class TransactionHistoryService {

    private static final Set<String> VALID_TRANSACTION_TYPES =
            Set.of("CONVERSION", "REDEMPTION", "EXPIRATION");

    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;

    public TransactionHistoryService(
            TransactionRepository transactionRepository,
            WalletRepository walletRepository) {

        this.transactionRepository = transactionRepository;
        this.walletRepository = walletRepository;
    }

    // Retrieve all transactions for a user
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionHistory(Long userId) {

        Wallet wallet = getWallet(userId);

        return transactionRepository
                .findByWalletIdOrderByCreatedAtDescIdDesc(
                        wallet.getId()
                );
    }

    // Retrieve transactions by type
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByType(
            Long userId,
            String type) {

        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException(
                    "Transaction type cannot be empty."
            );
        }

        String normalizedType =
                type.trim().toUpperCase(Locale.ROOT);

        if (!VALID_TRANSACTION_TYPES.contains(normalizedType)) {
            throw new IllegalArgumentException(
                    "Invalid transaction type."
            );
        }

        Wallet wallet = getWallet(userId);

        return transactionRepository
                .findByWalletIdAndTypeOrderByCreatedAtDescIdDesc(
                        wallet.getId(),
                        normalizedType
                );
    }

    // Find the wallet belonging to the user
    private Wallet getWallet(Long userId) {

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException(
                    "User ID must be a positive number."
            );
        }

        return walletRepository.findByUserId(userId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Wallet not found."
                ));
    }
}
