
package ie.nci.revalue.service;

import ie.nci.revalue.entity.User;
import ie.nci.revalue.entity.Wallet;
import ie.nci.revalue.repository.UserRepository;
import ie.nci.revalue.repository.WalletRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            WalletRepository walletRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(String fullName, String email, String password) {

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name is required.");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required.");
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }

        String normalizedEmail = email.trim().toLowerCase(
                java.util.Locale.ROOT
        );

        if (!normalizedEmail.matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Invalid email address.");
        }

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalStateException(
                    "Email address is already registered."
            );
        }

        String passwordHash = passwordEncoder.encode(password);

        User user = new User();
        user.setFullName(fullName.trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordHash);
        user.setRole("USER");

        User savedUser = userRepository.save(user);

        Wallet wallet = new Wallet(savedUser);

        walletRepository.save(wallet);

        return savedUser;
    }


    public User authenticate(String email, String password) {

        if (email == null || email.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Email and password are required."
            );
        }

        String normalizedEmail = email.trim().toLowerCase(
                java.util.Locale.ROOT
        );

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new org.springframework.security
                        .authentication.BadCredentialsException(
                        "Invalid email or password."
                ));

        if (!passwordEncoder.matches(
                password, user.getPasswordHash())) {

            throw new org.springframework.security
                    .authentication.BadCredentialsException(
                    "Invalid email or password."
            );
        }

        return user;
    }

    public User getAuthenticatedUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new org.springframework.security.core
                                .userdetails.UsernameNotFoundException(
                                "Authenticated user not found."
                        )
                );
    }

}

