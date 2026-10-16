package ie.nci.revalue.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "wallets")
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "balance", nullable = false,
            precision = 15, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    // Constructor required by JPA
    public Wallet() {
    }

    // Constructor for creating a user's wallet
    public Wallet(User user) {
        this.user = user;
        this.balance = BigDecimal.ZERO;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    // Setter for the wallet balance
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}