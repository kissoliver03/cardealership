package hu.mik.pte.prog5.carmanager.controller;

import hu.mik.pte.prog5.carmanager.dto.LoginRequest;
import hu.mik.pte.prog5.carmanager.dto.LoginResponse;
import hu.mik.pte.prog5.carmanager.model.AppUser;
import hu.mik.pte.prog5.carmanager.model.Customer;
import hu.mik.pte.prog5.carmanager.model.Role;
import hu.mik.pte.prog5.carmanager.service.CustomUserDetailsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication")
public class AuthRestController {

    private final CustomUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;

    public AuthRestController(CustomUserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        AppUser user = userDetailsService.findByUsername(request.username());
        if (user == null || !Boolean.TRUE.equals(user.getEnabled())
                || !passwordEncoder.matches(request.password(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        List<String> roles = user.getRoles().stream()
                .map(Role::getRoleName)
                .toList();
        Customer customer = user.getCustomer();

        LoginResponse response = new LoginResponse(
                user.getUsername(),
                roles,
                customer != null ? customer.getCustomerId() : null,
                customer != null ? customer.getFullName() : null,
                customer != null && Boolean.TRUE.equals(customer.getIsRegularCustomer())
        );
        return ResponseEntity.ok(response);
    }
}
