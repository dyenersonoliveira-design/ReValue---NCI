
package ie.nci.revalue.controller;

import ie.nci.revalue.dto.LoyaltyAccountDTO;
import ie.nci.revalue.entity.User;
import ie.nci.revalue.service.AuthService;
import ie.nci.revalue.service.LoyaltyAccountService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/loyalty-accounts")
public class LoyaltyAccountController {

    private final LoyaltyAccountService loyaltyAccountService;
    private final AuthService authService;

    public LoyaltyAccountController(
            LoyaltyAccountService loyaltyAccountService,
            AuthService authService) {

        this.loyaltyAccountService = loyaltyAccountService;
        this.authService = authService;
    }

    @GetMapping
    public List<LoyaltyAccountDTO> getLoyaltyAccounts(
            Authentication authentication) {

        User user = authService.getAuthenticatedUser(
                authentication.getName()
        );

        return loyaltyAccountService.getLoyaltyAccounts(
                user.getId()
        );
    }
}
