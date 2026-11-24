
package ie.nci.revalue.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.NoSuchElementException;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import ie.nci.revalue.entity.LoyaltyProvider;
import ie.nci.revalue.entity.LoyaltyAccount;
import ie.nci.revalue.entity.Wallet;
import ie.nci.revalue.entity.User;
import ie.nci.revalue.entity.Transaction;
import ie.nci.revalue.entity.CreditBatch;

import ie.nci.revalue.repository.LoyaltyProviderRepository;
import ie.nci.revalue.repository.LoyaltyAccountRepository;
import ie.nci.revalue.repository.WalletRepository;
import ie.nci.revalue.repository.TransactionRepository;
import ie.nci.revalue.repository.CreditBatchRepository;

class ConversionServiceTest {

    private LoyaltyProviderRepository providerRepository;
    private LoyaltyAccountRepository loyaltyAccountRepository;
    private WalletRepository walletRepository;
    private TransactionRepository transactionRepository;
    private CreditBatchRepository creditBatchRepository;

    private ConversionService conversionService;

    private LoyaltyProvider provider;
    private LoyaltyAccount loyaltyAccount;
    private Wallet wallet;

    @BeforeEach
    void setUp() {

        providerRepository =
                mock(LoyaltyProviderRepository.class);

        loyaltyAccountRepository =
                mock(LoyaltyAccountRepository.class);

        walletRepository =
                mock(WalletRepository.class);

        transactionRepository =
                mock(TransactionRepository.class);

        creditBatchRepository =
                mock(CreditBatchRepository.class);

        conversionService = new ConversionService(
                providerRepository,
                walletRepository,
                transactionRepository,
                creditBatchRepository,
                loyaltyAccountRepository
        );

        provider = new LoyaltyProvider(
                "Test Rewards",
                "Test loyalty programme",
                new BigDecimal("0.10")
        );

        User user = new User(
                "Test User",
                "test@example.com",
                "test-password-hash"
        );

        wallet = new Wallet(user);

        loyaltyAccount = new LoyaltyAccount(
                user,
                provider,
                new BigDecimal("1500.00")
        );

        when(walletRepository.findByUserIdForUpdate(1L))
                .thenReturn(Optional.of(wallet));

        when(providerRepository.findById(1L))
                .thenReturn(Optional.of(provider));

        when(loyaltyAccountRepository
                .findByUserIdAndProviderIdForUpdate(1L, 1L))
                .thenReturn(Optional.of(loyaltyAccount));

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void shouldCalculateCreditsCorrectly() {

        BigDecimal result = conversionService.calculateCredits(
                new BigDecimal("1000"),
                new BigDecimal("0.10")
        );

        assertEquals(new BigDecimal("100.00"), result);
    }

    @Test
    void shouldRejectNegativePoints() {

        assertThrows(IllegalArgumentException.class, () ->
                conversionService.calculateCredits(
                        new BigDecimal("-100"),
                        new BigDecimal("0.10")
                )
        );
    }

    @Test
    void shouldRejectZeroPoints() {

        assertThrows(IllegalArgumentException.class, () ->
                conversionService.calculateCredits(
                        BigDecimal.ZERO,
                        new BigDecimal("0.10")
                )
        );
    }

    @Test
    void shouldRejectZeroConversionRate() {

        assertThrows(IllegalArgumentException.class, () ->
                conversionService.calculateCredits(
                        new BigDecimal("1000"),
                        BigDecimal.ZERO
                )
        );
    }

    @Test
    void shouldRejectInvalidDecimalPrecision() {

        assertThrows(IllegalArgumentException.class, () ->
                conversionService.calculateCredits(
                        new BigDecimal("100.123"),
                        new BigDecimal("0.10")
                )
        );
    }

    @Test
    void shouldRejectConversionBelowMinimumCredit() {

        assertThrows(IllegalArgumentException.class, () ->
                conversionService.calculateCredits(
                        new BigDecimal("0.01"),
                        new BigDecimal("0.10")
                )
        );
    }

    @Test
    void shouldRejectAmountAboveMaximumLimit() {

        assertThrows(IllegalArgumentException.class, () ->
                conversionService.calculateCredits(
                        new BigDecimal("10000000000000.00"),
                        new BigDecimal("0.10")
                )
        );
    }

    @Test
    void shouldConvertPointsAndUpdateWallet() {

        Transaction result = conversionService.convertPoints(
                1L,
                1L,
                new BigDecimal("1000")
        );

        assertEquals(
                new BigDecimal("500.00"),
                loyaltyAccount.getPointsBalance()
        );

        assertEquals(
                new BigDecimal("100.00"),
                wallet.getBalance()
        );

        assertEquals("CONVERSION", result.getType());

        assertEquals(
                new BigDecimal("100.00"),
                result.getAmount()
        );

        verify(loyaltyAccountRepository).save(loyaltyAccount);
        verify(walletRepository).save(wallet);

        verify(transactionRepository)
                .save(any(Transaction.class));

        verify(creditBatchRepository)
                .save(any(CreditBatch.class));
    }

    @Test
    void shouldCreateCreditBatchWithThirtyDayValidity() {

        conversionService.convertPoints(
                1L,
                1L,
                new BigDecimal("1000")
        );

        ArgumentCaptor<CreditBatch> captor =
                ArgumentCaptor.forClass(CreditBatch.class);

        verify(creditBatchRepository).save(captor.capture());

        CreditBatch batch = captor.getValue();

        assertEquals(
                new BigDecimal("100.00"),
                batch.getOriginalAmount()
        );

        assertEquals(
                new BigDecimal("100.00"),
                batch.getRemainingAmount()
        );

        assertEquals(
                batch.getCreatedAt().plusDays(30),
                batch.getExpiresAt()
        );
    }

    @Test
    void shouldRejectConversionFromInactiveProvider() {

        provider.setActive(false);

        assertThrows(IllegalStateException.class, () ->
                conversionService.convertPoints(
                        1L,
                        1L,
                        new BigDecimal("1000")
                )
        );

        verify(walletRepository)
                .findByUserIdForUpdate(1L);

        verify(walletRepository, never())
                .save(any(Wallet.class));

        verifyNoInteractions(loyaltyAccountRepository);
        verifyNoInteractions(transactionRepository);
        verifyNoInteractions(creditBatchRepository);
    }

    @Test
    void shouldRejectConversionWithInsufficientPoints() {

        assertThrows(IllegalStateException.class, () ->
                conversionService.convertPoints(
                        1L,
                        1L,
                        new BigDecimal("2000")
                )
        );

        assertEquals(
                new BigDecimal("1500.00"),
                loyaltyAccount.getPointsBalance()
        );

        assertEquals(
                0,
                wallet.getBalance().signum()
        );

        verify(loyaltyAccountRepository, never())
                .save(any(LoyaltyAccount.class));

        verify(walletRepository, never())
                .save(any(Wallet.class));

        verifyNoInteractions(transactionRepository);
        verifyNoInteractions(creditBatchRepository);
    }

    @Test
    void shouldRejectConversionWithoutLoyaltyAccount() {

        when(loyaltyAccountRepository
                .findByUserIdAndProviderIdForUpdate(1L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () ->
                conversionService.convertPoints(
                        1L,
                        1L,
                        new BigDecimal("1000")
                )
        );

        verify(walletRepository, never())
                .save(any(Wallet.class));

        verify(loyaltyAccountRepository, never())
                .save(any(LoyaltyAccount.class));

        verifyNoInteractions(transactionRepository);
        verifyNoInteractions(creditBatchRepository);
    }

    @Test
    void shouldAllowConversionOfEntirePointsBalance() {

        Transaction result = conversionService.convertPoints(
                1L,
                1L,
                new BigDecimal("1500")
        );

        assertEquals(
                0,
                loyaltyAccount.getPointsBalance().signum()
        );

        assertEquals(
                new BigDecimal("150.00"),
                wallet.getBalance()
        );

        assertEquals(
                new BigDecimal("150.00"),
                result.getAmount()
        );
    }
}
