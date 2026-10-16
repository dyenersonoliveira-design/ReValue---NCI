package ie.nci.revalue.service;

import ie.nci.revalue.entity.User;
import ie.nci.revalue.entity.Wallet;
import ie.nci.revalue.repository.WalletRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class WalletService {

    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Transactional
    public Wallet createWallet(User user) {

        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException(
                    "A saved user is required to create a wallet."
            );
        }

        if (walletRepository.existsByUserId(user.getId())) {
            throw new IllegalStateException(
                    "This user already has a wallet."
            );
        }

        Wallet wallet = new Wallet(user);

        return walletRepository.save(wallet);
    }

    @Transactional(readOnly = true)
    public Optional<Wallet> getWalletByUserId(Long userId) {
        return walletRepository.findByUserId(userId);
    }
}