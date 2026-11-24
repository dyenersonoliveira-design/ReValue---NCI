
package ie.nci.revalue.service;

import ie.nci.revalue.repository.CreditBatchRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Profile("!test")
public class CreditExpirationScheduler {

    private static final Logger logger =
            LoggerFactory.getLogger(CreditExpirationScheduler.class);

    private final CreditBatchRepository creditBatchRepository;
    private final CreditExpirationService creditExpirationService;

    public CreditExpirationScheduler(
            CreditBatchRepository creditBatchRepository,
            CreditExpirationService creditExpirationService) {

        this.creditBatchRepository = creditBatchRepository;
        this.creditExpirationService = creditExpirationService;
    }

    // Automatically process expired credits every five minutes
    @Scheduled(fixedDelay = 300000)
    public void processExpiredCredits() {

        LocalDateTime now = LocalDateTime.now();

        List<Long> userIds = creditBatchRepository
                .findUserIdsWithExpiredCredits(now);

        if (userIds.isEmpty()) {
            return;
        }

        logger.info(
                "Processing expired credits for {} users.",
                userIds.size()
        );

        for (Long userId : userIds) {

            try {

                BigDecimal expiredAmount =
                        creditExpirationService.expireCredits(userId);

                if (expiredAmount.compareTo(BigDecimal.ZERO) > 0) {

                    logger.info(
                            "Expired {} credits for user ID {}.",
                            expiredAmount,
                            userId
                    );
                }

            } catch (Exception exception) {

                logger.error(
                        "Failed to process expired credits for user ID {}.",
                        userId,
                        exception
                );
            }
        }
    }

}
