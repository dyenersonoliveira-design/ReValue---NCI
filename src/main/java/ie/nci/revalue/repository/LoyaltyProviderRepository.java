package ie.nci.revalue.repository;

import ie.nci.revalue.entity.LoyaltyProvider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoyaltyProviderRepository
        extends JpaRepository<LoyaltyProvider, Long> {

    Optional<LoyaltyProvider> findByName(String name);

    List<LoyaltyProvider> findByActiveTrue();

    boolean existsByName(String name);
}