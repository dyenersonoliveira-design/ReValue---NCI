
package ie.nci.revalue.controller;

import ie.nci.revalue.entity.User;
import ie.nci.revalue.service.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public record RegistrationRequest(
            String fullName,
            String email,
            String password
    ) {}

    public record RegistrationResponse(
            Long userId,
            String fullName,
            String email,
            String message
    ) {}

    public record LoginRequest(
            String email,
            String password
    ) {}

    public record LoginResponse(
            Long userId,
            String fullName,
            String email,
            String message
    ) {}

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request) {

        User user = authService.authenticate(
                request.email(),
                request.password()
        );

        LoginResponse response = new LoginResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                "Credentials verified successfully."
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(
            @RequestBody RegistrationRequest request) {

        User user = authService.register(
                request.fullName(),
                request.email(),
                request.password()
        );

        RegistrationResponse response = new RegistrationResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                "User registered successfully."
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
