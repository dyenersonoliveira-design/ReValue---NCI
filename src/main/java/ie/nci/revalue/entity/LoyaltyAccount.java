package ie.nci.revalue.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "loyalty_accounts",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_loyalty_account_user_provider",
                        columnNames = {"user_id", "provider_id"}
                )
        }
)
public class LoyaltyAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "provider_id", nullable = false)
    private LoyaltyProvider provider;

    @Column(
            name = "points_balance",
            nullable = false,
            precision = 15,
            scale = 2
    )
    private BigDecimal pointsBalance = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected LoyaltyAccount() {
    }

    public LoyaltyAccount(
            User user,
            LoyaltyProvider provider,
            BigDecimal pointsBalance) {

        if (user == null || provider == null) {
            throw new IllegalArgumentException(
                    "User and loyalty provider are required."
            );
        }

        this.user = user;
        this.provider = provider;

        setPointsBalance(pointsBalance);
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public LoyaltyProvider getProvider() {
        return provider;
    }

    public BigDecimal getPointsBalance() {
        return pointsBalance;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    private void setPointsBalance(BigDecimal pointsBalance) {

        if (pointsBalance == null
                || pointsBalance.signum() < 0
                || pointsBalance.scale() > 2
                || pointsBalance.compareTo(
                new BigDecimal("9999999999999.99")) > 0) {

            throw new IllegalArgumentException(
                    "Invalid loyalty points balance."
            );
        }

        this.pointsBalance = pointsBalance;
    }

    public void deductPoints(BigDecimal points) {

        if (points == null
                || points.signum() <= 0
                || points.scale() > 2) {

            throw new IllegalArgumentException(
                    "Points must be a positive amount with up to two decimal places."
            );
        }

        if (pointsBalance.compareTo(points) < 0) {
            throw new IllegalStateException(
                    "Insufficient loyalty points."
            );
        }

        setPointsBalance(pointsBalance.subtract(points));
    }
    // Add loyalty points to an existing account
    public void addPoints(BigDecimal points) {

        if (points == null
                || points.signum() <= 0
                || points.scale() > 2) {

            throw new IllegalArgumentException(
                    "Points must be a positive amount "
                            + "with up to two decimal places."
            );
        }

        setPointsBalance(pointsBalance.add(points));
    }
}