package ie.nci.revalue.service;

import ie.nci.revalue.repository.LoyaltyProviderRepository;
import ie.nci.revalue.repository.LoyaltyAccountRepository;
import ie.nci.revalue.repository.WalletRepository;
import ie.nci.revalue.repository.TransactionRepository;
import ie.nci.revalue.repository.CreditBatchRepository;

import ie.nci.revalue.entity.LoyaltyProvider;
import ie.nci.revalue.entity.LoyaltyAccount;
import ie.nci.revalue.entity.Wallet;
import ie.nci.revalue.entity.Transaction;
import ie.nci.revalue.entity.CreditBatch;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.NoSuchElementException;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
public class ConversionService {

    private static final BigDecimal MAX_AMOUNT =
            new BigDecimal("9999999999999.99");

    private final LoyaltyProviderRepository loyaltyProviderRepository;
    private final LoyaltyAccountRepository loyaltyAccountRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final CreditBatchRepository creditBatchRepository;

    public ConversionService(
            LoyaltyProviderRepository loyaltyProviderRepository,
            WalletRepository walletRepository,
            TransactionRepository transactionRepository,
            CreditBatchRepository creditBatchRepository,
            LoyaltyAccountRepository loyaltyAccountRepository) {

        this.loyaltyProviderRepository = loyaltyProviderRepository;
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.creditBatchRepository = creditBatchRepository;
        this.loyaltyAccountRepository = loyaltyAccountRepository;
    }

    public BigDecimal calculateCredits(
            BigDecimal points,
            BigDecimal conversionRate) {

        if (points == null || conversionRate == null) {
            throw new IllegalArgumentException(
                    "Points and conversion rate cannot be null."
            );
        }

        if (points.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Points must be greater than zero."
            );
        }

        if (points.scale() > 2) {
            throw new IllegalArgumentException(
                    "Points cannot have more than two decimal places."
            );
        }

        if (points.compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException(
                    "Points exceed the maximum permitted amount."
            );
        }

        if (conversionRate.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Conversion rate must be greater than zero."
            );
        }

        BigDecimal credits = points.multiply(conversionRate)
                .setScale(2, RoundingMode.HALF_UP);

        if (credits.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Conversion must result in at least 0.01 credits."
            );
        }

        if (credits.compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException(
                    "Converted credits exceed the maximum permitted amount."
            );
        }

        return credits;
    }

    public LoyaltyProvider getActiveProvider(Long providerId) {

        if (providerId == null || providerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid loyalty provider ID."
            );
        }

        LoyaltyProvider provider = loyaltyProviderRepository
                .findById(providerId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Loyalty provider not found."
                ));

        if (!provider.isActive()) {
            throw new IllegalStateException(
                    "This loyalty provider is not active."
            );
        }

        return provider;
    }

    @Transactional
    public Transaction convertPoints(
            Long userId,
            Long providerId,
            BigDecimal points) {

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid user ID."
            );
        }

        if (providerId == null || providerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid loyalty provider ID."
            );
        }

        if (points == null
                || points.signum() <= 0
                || points.scale() > 2
                || points.compareTo(MAX_AMOUNT) > 0) {

            throw new IllegalArgumentException(
                    "Invalid loyalty points amount."
            );
        }

        // Lock the user's wallet first
        Wallet wallet = walletRepository
                .findByUserIdForUpdate(userId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Wallet not found."
                ));

        // Validate the loyalty provider
        LoyaltyProvider provider = getActiveProvider(providerId);

        // Lock the user's loyalty account
        LoyaltyAccount loyaltyAccount = loyaltyAccountRepository
                .findByUserIdAndProviderIdForUpdate(userId, providerId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Loyalty account not found."
                ));

        // Calculate the equivalent ReValue credits
        BigDecimal credits = calculateCredits(
                points,
                provider.getConversionRate()
        );

        // Validate the resulting wallet balance
        BigDecimal newBalance = wallet.getBalance().add(credits);

        if (newBalance.compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalStateException(
                    "Wallet balance exceeds the maximum permitted amount."
            );
        }

        // Validate and deduct the available loyalty points
        loyaltyAccount.deductPoints(points);
        loyaltyAccountRepository.save(loyaltyAccount);

        // Update the ReValue wallet
        wallet.setBalance(newBalance);
        walletRepository.save(wallet);

        // Record the conversion transaction
        Transaction transaction = new Transaction(
                wallet,
                "CONVERSION",
                credits
        );

        Transaction savedTransaction =
                transactionRepository.save(transaction);

        // Create a credit batch with a 30-day expiration period
        CreditBatch creditBatch = new CreditBatch(
                wallet,
                credits
        );

        creditBatchRepository.save(creditBatch);

        return savedTransaction;
    }
}