
package ie.nci.revalue.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "point_allocations")
public class PointAllocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "admin_id", nullable = false)
    private User administrator;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "provider_id", nullable = false)
    private LoyaltyProvider provider;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal points;

    @Column(nullable = false, length = 500)
    private String reason;

    @Column(name = "created_at", nullable = false,
            updatable = false)
    private LocalDateTime createdAt;

    // Constructor required by JPA
    protected PointAllocation() {
    }

    // Constructor for recording a point allocation
    public PointAllocation(
            User administrator,
            User user,
            LoyaltyProvider provider,
            BigDecimal points,
            String reason) {

        this.administrator = administrator;
        this.user = user;
        this.provider = provider;
        this.points = points;
        this.reason = reason;
    }

    // Automatically record the allocation timestamp
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // Getters
    public Long getId() {
        return id;
    }

    public User getAdministrator() {
        return administrator;
    }

    public User getUser() {
        return user;
    }

    public LoyaltyProvider getProvider() {
        return provider;
    }

    public BigDecimal getPoints() {
        return points;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
