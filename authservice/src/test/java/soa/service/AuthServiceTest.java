
package soa.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import soa.config.JwtUtil;
import soa.model.User;
import soa.repo.UserRepo;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepo userRepo;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setEmail("test@gmail.com");
        user.setPassword("Test@123");
        user.setRole("CUSTOMER");
    }

    // 1. Successful registration
    @Test
    void testRegister() {

        when(userRepo.existsByEmail("test@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Test@123"))
                .thenReturn("encodedPassword");

        when(userRepo.save(user)).thenReturn(user);

        User result = authService.register(user);

        assertNotNull(result);
        assertEquals("encodedPassword", result.getPassword());

        verify(userRepo).save(user);
    }

    // 2. Duplicate email registration
    @Test
    void testRegisterDuplicateEmail() {

        when(userRepo.existsByEmail("test@gmail.com"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> authService.register(user));

        verify(userRepo, never()).save(any(User.class));
    }

    // 3. Default role assignment
    @Test
    void testDefaultRole() {

        user.setRole(null);

        when(userRepo.existsByEmail("test@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Test@123"))
                .thenReturn("encodedPassword");

        when(userRepo.save(user)).thenReturn(user);

        User result = authService.register(user);

        assertEquals("CUSTOMER", result.getRole());
    }

    // 4. Successful login
    @Test
    void testLoginSuccess() {

        user.setPassword("encodedPassword");

        when(userRepo.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "Test@123", "encodedPassword"))
                .thenReturn(true);

        when(jwtUtil.generateToken(
                "test@gmail.com", "CUSTOMER"))
                .thenReturn("sample-jwt-token");

        String token = authService.login(
                "test@gmail.com", "Test@123");

        assertNotNull(token);
        assertEquals("sample-jwt-token", token);
    }

    // 5. Login with invalid email
    @Test
    void testLoginInvalidEmail() {

        when(userRepo.findByEmail("wrong@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> authService.login(
                        "wrong@gmail.com", "Test@123"));
    }

    // 6. Login with incorrect password
    @Test
    void testLoginWrongPassword() {

        user.setPassword("encodedPassword");

        when(userRepo.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "Wrong@123", "encodedPassword"))
                .thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> authService.login(
                        "test@gmail.com", "Wrong@123"));
    }

    // 7. Verify JWT token generation
    @Test
    void testJwtTokenGeneration() {

        user.setPassword("encodedPassword");

        when(userRepo.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "Test@123", "encodedPassword"))
                .thenReturn(true);

        when(jwtUtil.generateToken(
                "test@gmail.com", "CUSTOMER"))
                .thenReturn("jwt-token");

        String result = authService.login(
                "test@gmail.com", "Test@123");

        assertEquals("jwt-token", result);

        verify(jwtUtil).generateToken(
                "test@gmail.com", "CUSTOMER");
    }
}
