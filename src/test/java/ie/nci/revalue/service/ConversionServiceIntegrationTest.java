
package ie.nci.revalue.service;

import ie.nci.revalue.entity.User;
import ie.nci.revalue.entity.Wallet;
import ie.nci.revalue.entity.LoyaltyProvider;
import ie.nci.revalue.entity.LoyaltyAccount;
import ie.nci.revalue.entity.CreditBatch;

import ie.nci.revalue.repository.UserRepository;
import ie.nci.revalue.repository.WalletRepository;
import ie.nci.revalue.repository.LoyaltyProviderRepository;
import ie.nci.revalue.repository.LoyaltyAccountRepository;
import ie.nci.revalue.repository.CreditBatchRepository;
import ie.nci.revalue.repository.TransactionRepository;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Callable;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.jdbc.core.JdbcTemplate;


import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:mysql://localhost:3306/revalue_test_db",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@ActiveProfiles("test")
class ConversionServiceIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ConversionService conversionService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private LoyaltyProviderRepository providerRepository;

    @Autowired
    private LoyaltyAccountRepository loyaltyAccountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @MockitoSpyBean
    private CreditBatchRepository creditBatchRepository;

    @Test
    void shouldConnectToTestDatabase() {

        String databaseName = jdbcTemplate.queryForObject(
                "SELECT DATABASE()",
                String.class
        );

        assertEquals("revalue_test_db", databaseName);
    }

    @Test
    void shouldRollbackConversionWhenCreditBatchCreationFails() {

        // Confirm test database isolation
        assertEquals(
                "revalue_test_db",
                jdbcTemplate.queryForObject(
                        "SELECT DATABASE()",
                        String.class
                )
        );

        // Create test user
        User user = userRepository.save(
                new User(
                        "Rollback Test User",
                        "rollback@revalue.test",
                        "test-password-hash"
                )
        );

        // Create test wallet
        Wallet wallet = walletRepository.save(
                new Wallet(user)
        );

        // Create test loyalty provider
        LoyaltyProvider provider = providerRepository.save(
                new LoyaltyProvider(
                        "Rollback Test Rewards",
                        "Integration testing provider",
                        new BigDecimal("0.50")
                )
        );

        // Create loyalty account with 1000 points
        loyaltyAccountRepository.save(
                new LoyaltyAccount(
                        user,
                        provider,
                        new BigDecimal("1000.00")
                )
        );

        Long userId = user.getId();
        Long providerId = provider.getId();
        Long walletId = wallet.getId();

        // Simulate a failure during credit batch creation
        doAnswer(invocation -> {

            // Flush pending database changes before failure
            walletRepository.flush();

            throw new IllegalStateException(
                    "Simulated credit batch creation failure."
            );

        }).when(creditBatchRepository)
                .save(any(CreditBatch.class));

        // Attempt to convert 200 points into 100 credits
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> conversionService.convertPoints(
                        userId,
                        providerId,
                        new BigDecimal("200.00")
                )
        );

        assertEquals(
                "Simulated credit batch creation failure.",
                exception.getMessage()
        );

        // Reload loyalty account from database
        LoyaltyAccount updatedAccount =
                loyaltyAccountRepository
                        .findByUserIdAndProviderId(
                                userId,
                                providerId
                        )
                        .orElseThrow();

        // Reload wallet from database
        Wallet updatedWallet = walletRepository
                .findByUserId(userId)
                .orElseThrow();

        // Verify loyalty points were restored
        assertEquals(
                new BigDecimal("1000.00"),
                updatedAccount.getPointsBalance()
        );

        // Verify wallet balance was restored
        assertEquals(
                0,
                updatedWallet.getBalance().signum()
        );

        // Verify no transaction was persisted
        assertTrue(
                transactionRepository
                        .findByWalletIdOrderByCreatedAtDesc(walletId)
                        .isEmpty()
        );

        // Verify no credit batch was persisted
        assertTrue(
                creditBatchRepository
                        .findByWalletId(walletId)
                        .isEmpty()
        );
    }

    @Test
    void shouldPreventConcurrentDoubleSpending() throws Exception {

            assertEquals(
                    "revalue_test_db",
                    jdbcTemplate.queryForObject(
                            "SELECT DATABASE()", String.class
                    )
            );

            User user = userRepository.save(
                    new User(
                            "Concurrency Test User",
                            "concurrency@revalue.test",
                            "test-password-hash"
                    )
            );

            Wallet wallet = walletRepository.save(
                    new Wallet(user)
            );

            LoyaltyProvider provider = providerRepository.save(
                    new LoyaltyProvider(
                            "Concurrency Test Rewards",
                            "Concurrent conversion testing",
                            new BigDecimal("0.50")
                    )
            );

            loyaltyAccountRepository.save(
                    new LoyaltyAccount(
                            user,
                            provider,
                            new BigDecimal("500.00")
                    )
            );

            Long userId = user.getId();
            Long providerId = provider.getId();
            Long walletId = wallet.getId();

            ExecutorService executor =
                    Executors.newFixedThreadPool(2);

            CountDownLatch readyLatch = new CountDownLatch(2);
            CountDownLatch startLatch = new CountDownLatch(1);

            Callable<Boolean> conversionTask = () -> {

                readyLatch.countDown();

                if (!startLatch.await(10, TimeUnit.SECONDS)) {
                    throw new IllegalStateException(
                            "Concurrent test start timed out."
                    );
                }

                try {

                    conversionService.convertPoints(
                            userId,
                            providerId,
                            new BigDecimal("400.00")
                    );

                    return true;

                } catch (IllegalStateException exception) {

                    if ("Insufficient loyalty points."
                            .equals(exception.getMessage())) {
                        return false;
                    }

                    throw exception;
                }
            };

            try {

                Future<Boolean> firstRequest =
                        executor.submit(conversionTask);

                Future<Boolean> secondRequest =
                        executor.submit(conversionTask);

                assertTrue(
                        readyLatch.await(10, TimeUnit.SECONDS)
                );

                startLatch.countDown();

                boolean firstResult =
                        firstRequest.get(30, TimeUnit.SECONDS);

                boolean secondResult =
                        secondRequest.get(30, TimeUnit.SECONDS);

                // Exactly one conversion must succeed
                assertNotEquals(firstResult, secondResult);

                LoyaltyAccount updatedAccount =
                        loyaltyAccountRepository
                                .findByUserIdAndProviderId(
                                        userId,
                                        providerId
                                )
                                .orElseThrow();

                Wallet updatedWallet = walletRepository
                        .findByUserId(userId)
                        .orElseThrow();

                assertEquals(
                        new BigDecimal("100.00"),
                        updatedAccount.getPointsBalance()
                );

                assertEquals(
                        new BigDecimal("200.00"),
                        updatedWallet.getBalance()
                );

                assertEquals(
                        1,
                        transactionRepository
                                .findByWalletIdOrderByCreatedAtDesc(walletId)
                                .size()
                );

                assertEquals(
                        1,
                        creditBatchRepository
                                .findByWalletId(walletId)
                                .size()
                );

                assertEquals(
                        new BigDecimal("200.00"),
                        creditBatchRepository
                                .findByWalletId(walletId)
                                .get(0)
                                .getRemainingAmount()
                );

            } finally {

                startLatch.countDown();
                executor.shutdownNow();
                executor.awaitTermination(30, TimeUnit.SECONDS);
            }
        }

    }

