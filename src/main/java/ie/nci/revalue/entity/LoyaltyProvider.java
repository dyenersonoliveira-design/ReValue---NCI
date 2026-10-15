package ie.nci.revalue.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "loyalty_providers")
public class LoyaltyProvider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "conversion_rate", nullable = false,
            precision = 10, scale = 4)
    private BigDecimal conversionRate;

    @Column(nullable = false)
    private boolean active = true;

    // Constructor required by JPA
    public LoyaltyProvider() {
    }

    // Constructor for creating a loyalty provider
    public LoyaltyProvider(String name, String description,
                           BigDecimal conversionRate) {
        this.name = name;
        this.description = description;
        this.conversionRate = conversionRate;
        this.active = true;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getConversionRate() {
        return conversionRate;
    }

    public boolean isActive() {
        return active;
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setConversionRate(BigDecimal conversionRate) {
        this.conversionRate = conversionRate;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}