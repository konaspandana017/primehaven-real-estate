
package soa.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import soa.config.JwtUtil;
import soa.model.User;
import soa.repo.UserRepo;

@Service
public class AuthService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(
            UserRepo userRepo,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil) {

        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // CUSTOMER REGISTRATION
    public User register(User user) {

        if (userRepo.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException(
                    "Email already registered");
        }

        user.setPassword(
                passwordEncoder.encode(user.getPassword()));

        // Public registration always creates CUSTOMER
        user.setRole("CUSTOMER");

        return userRepo.save(user);
    }

    // CUSTOMER / ADMIN LOGIN
    public String login(String email, String password) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid email or password"));

        if (!passwordEncoder.matches(
                password,
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid email or password");
        }

        // Generate JWT with userId, email and role
        return jwtUtil.generateToken(
                user.getUserId(),
                user.getEmail(),
                user.getRole());
    }
}
