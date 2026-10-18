package ie.nci.revalue.service;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import ie.nci.revalue.entity.LoyaltyProvider;
import ie.nci.revalue.entity.Wallet;
import ie.nci.revalue.entity.User;
import ie.nci.revalue.entity.Transaction;
import ie.nci.revalue.entity.CreditBatch;

import ie.nci.revalue.repository.LoyaltyProviderRepository;
import ie.nci.revalue.repository.WalletRepository;
import ie.nci.revalue.repository.TransactionRepository;
import ie.nci.revalue.repository.CreditBatchRepository;

class ConversionServiceTest {

    private final ConversionService conversionService =
            new ConversionService(null, null, null, null);

    @Test
    void shouldCalculateCreditsCorrectly() {

        BigDecimal points = new BigDecimal("1000");
        BigDecimal rate = new BigDecimal("0.10");

        BigDecimal result =
                conversionService.calculateCredits(points, rate);

        assertEquals(new BigDecimal("100.00"), result);
    }

    @Test
    void shouldRejectNegativePoints() {

        BigDecimal points = new BigDecimal("-100");
        BigDecimal rate = new BigDecimal("0.10");

        assertThrows(IllegalArgumentException.class, () ->
                conversionService.calculateCredits(points, rate)
        );
    }

    @Test
    void shouldRejectZeroConversionRate() {

        BigDecimal points = new BigDecimal("1000");
        BigDecimal rate = BigDecimal.ZERO;

        assertThrows(IllegalArgumentException.class, () ->
                conversionService.calculateCredits(points, rate)
        );
    }
    @Test
    void shouldConvertPointsAndUpdateWallet() {

        // Arrange: create mocked repositories
        LoyaltyProviderRepository providerRepository =
                mock(LoyaltyProviderRepository.class);

        WalletRepository walletRepository =
                mock(WalletRepository.class);

        TransactionRepository transactionRepository =
                mock(TransactionRepository.class);

        CreditBatchRepository creditBatchRepository =
                mock(CreditBatchRepository.class);

        ConversionService service = new ConversionService(
                providerRepository,
                walletRepository,
                transactionRepository,
                creditBatchRepository
        );

        // Create a simulated loyalty provider
        LoyaltyProvider provider = new LoyaltyProvider(
                "Test Rewards",
                "Test loyalty programme",
                new BigDecimal("0.10")
        );

        // Create a simulated user and wallet
        User user = new User(
                "Test User",
                "test@example.com",
                "test-password-hash"
        );

        Wallet wallet = new Wallet(user);

        // Configure mocked repository responses
        when(providerRepository.findById(1L))
                .thenReturn(Optional.of(provider));

        when(walletRepository.findByUserIdForUpdate(1L))
                .thenReturn(Optional.of(wallet));

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act: convert 1000 points
        Transaction result = service.convertPoints(
                1L,
                1L,
                new BigDecimal("1000")
        );

        // Assert: verify wallet balance
        assertEquals(
                new BigDecimal("100.00"),
                wallet.getBalance()
        );

        // Assert: verify transaction details
        assertEquals("CONVERSION", result.getType());

        assertEquals(
                new BigDecimal("100.00"),
                result.getAmount()
        );

        // Verify repository interactions
        verify(walletRepository).save(wallet);

        verify(transactionRepository)
                .save(any(Transaction.class));
    }
    @Test
    void shouldRejectConversionFromInactiveProvider() {

        LoyaltyProviderRepository providerRepository =
                mock(LoyaltyProviderRepository.class);

        WalletRepository walletRepository =
                mock(WalletRepository.class);

        TransactionRepository transactionRepository =
                mock(TransactionRepository.class);

        CreditBatchRepository creditBatchRepository =
                mock(CreditBatchRepository.class);

        ConversionService service = new ConversionService(
                providerRepository,
                walletRepository,
                transactionRepository,
                creditBatchRepository
        );

        LoyaltyProvider provider = new LoyaltyProvider(
                "Inactive Rewards",
                "Inactive loyalty programme",
                new BigDecimal("0.10")
        );

        provider.setActive(false);

        when(providerRepository.findById(1L))
                .thenReturn(Optional.of(provider));

        assertThrows(IllegalStateException.class, () ->
                service.convertPoints(
                        1L,
                        1L,
                        new BigDecimal("1000")
                )
        );

        verify(walletRepository, never())
                .findByUserIdForUpdate(anyLong());

        verify(transactionRepository, never())
                .save(any(Transaction.class));

        verifyNoInteractions(creditBatchRepository);
    }
}