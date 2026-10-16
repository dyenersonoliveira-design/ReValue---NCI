package ie.nci.revalue.service;

import ie.nci.revalue.repository.LoyaltyProviderRepository;
import ie.nci.revalue.repository.WalletRepository;
import ie.nci.revalue.repository.TransactionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import ie.nci.revalue.entity.LoyaltyProvider;
import java.util.NoSuchElementException;
import ie.nci.revalue.entity.Wallet;
import ie.nci.revalue.entity.Transaction;
import org.springframework.transaction.annotation.Transactional;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;

@Service
public class ConversionService {

    private final LoyaltyProviderRepository loyaltyProviderRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    public ConversionService(
            LoyaltyProviderRepository loyaltyProviderRepository,
            WalletRepository walletRepository,
            TransactionRepository transactionRepository) {

        this.loyaltyProviderRepository = loyaltyProviderRepository;
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
    }
    public BigDecimal calculateCredits(
            BigDecimal points,
            BigDecimal conversionRate) {

        if (points == null || conversionRate == null) {
            throw new IllegalArgumentException(
                    "Points and conversion rate cannot be null."
            );
        }

        if (points.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Points must be greater than zero."
            );
        }

        if (conversionRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Conversion rate must be greater than zero."
            );
        }

        BigDecimal credits = points.multiply(conversionRate)
                .setScale(2, RoundingMode.HALF_UP);

        if (credits.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Conversion must result in at least 0.01 credits."
            );
        }

        return credits;
    }
    public LoyaltyProvider getActiveProvider(Long providerId) {

        if (providerId == null) {
            throw new IllegalArgumentException(
                    "Provider ID cannot be null."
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

        // Validate input
        if (userId == null) {
            throw new IllegalArgumentException(
                    "User ID cannot be null."
            );
        }

        // Find and validate the loyalty provider
        LoyaltyProvider provider = getActiveProvider(providerId);

        // Calculate ReValue Credits
        BigDecimal credits = calculateCredits(
                points,
                provider.getConversionRate()
        );

        // Find and lock the user's wallet
        Wallet wallet = walletRepository
                .findByUserIdForUpdate(userId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Wallet not found for this user."
                ));

        // Update wallet balance
        BigDecimal newBalance = wallet.getBalance().add(credits);
        wallet.setBalance(newBalance);

        walletRepository.save(wallet);

        // Register the conversion transaction
        Transaction transaction = new Transaction(
                wallet,
                "CONVERSION",
                credits
        );

        return transactionRepository.save(transaction);
    }
}