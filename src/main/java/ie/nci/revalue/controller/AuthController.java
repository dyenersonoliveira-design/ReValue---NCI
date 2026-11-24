
package ie.nci.revalue.controller;

import ie.nci.revalue.entity.User;
import ie.nci.revalue.service.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.core.Authentication;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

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

    public record UserResponse(
            Long userId,
            String fullName,
            String email,
            String role
    ) {}

    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken csrfToken) {
        return csrfToken;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        // Verify user credentials
        User user = authService.authenticate(
                request.email(),
                request.password()
        );

        // Create authenticated user token
        UsernamePasswordAuthenticationToken authentication =
                UsernamePasswordAuthenticationToken.authenticated(
                        user.getEmail(),
                        null,
                        AuthorityUtils.createAuthorityList(
                                "ROLE_" + user.getRole()
                        )
                );

        // Protect against session fixation
        httpRequest.getSession(true);
        httpRequest.changeSessionId();

        // Invalidate the previous CSRF token after authentication
        HttpSessionCsrfTokenRepository csrfTokenRepository =
                new HttpSessionCsrfTokenRepository();

        csrfTokenRepository.saveToken(
                null,
                httpRequest,
                httpResponse
        );

        // Create and configure the security context
        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        // Persist authentication in the HTTP session
        HttpSessionSecurityContextRepository repository =
                new HttpSessionSecurityContextRepository();

        repository.saveContext(
                context,
                httpRequest,
                httpResponse
        );

        // Return successful login response
        LoginResponse response = new LoginResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                "Login successful."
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

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(
            Authentication authentication) {

        User user = authService.getAuthenticatedUser(
                authentication.getName()
        );

        UserResponse response = new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole()
        );

        return ResponseEntity.ok(response);
    }
}
