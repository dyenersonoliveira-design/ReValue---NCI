package ie.nci.revalue.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "credit_batches")
public class CreditBatch {

    private static final int CREDIT_VALIDITY_DAYS = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "wallet_id", nullable = false)
    private Wallet wallet;

    @Column(name = "original_amount", nullable = false,
            precision = 15, scale = 2)
    private BigDecimal originalAmount;

    @Column(name = "remaining_amount", nullable = false,
            precision = 15, scale = 2)
    private BigDecimal remainingAmount;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    // Default constructor required by JPA
    public CreditBatch() {
    }

    // Constructor for creating a new credit batch
    public CreditBatch(Wallet wallet, BigDecimal amount) {

        if (wallet == null || amount == null) {
            throw new IllegalArgumentException(
                    "Wallet and amount are required."
            );
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Credit amount must be greater than zero."
            );
        }

        this.wallet = wallet;
        this.originalAmount = amount;
        this.remainingAmount = amount;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = this.createdAt.plusDays(CREDIT_VALIDITY_DAYS);
    }

    // Getters
    public Long getId() {
        return id;
    }

    public Wallet getWallet() {
        return wallet;
    }

    public BigDecimal getOriginalAmount() {
        return originalAmount;
    }

    public BigDecimal getRemainingAmount() {
        return remainingAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    // Setter for remaining credits
    public void setRemainingAmount(BigDecimal remainingAmount) {

        if (remainingAmount == null
                || remainingAmount.compareTo(BigDecimal.ZERO) < 0
                || remainingAmount.compareTo(originalAmount) > 0) {

            throw new IllegalArgumentException(
                    "Remaining amount must be between zero and the original amount."
            );
        }

        this.remainingAmount = remainingAmount;
    }
}