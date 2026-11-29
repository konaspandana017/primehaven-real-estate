
package soa.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import soa.model.User;
import soa.service.AuthService;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .standaloneSetup(authController)
                .build();
    }

    // 1. Successful registration
    @Test
    void testRegister() throws Exception {

        User savedUser = new User();
        savedUser.setEmail("test@gmail.com");
        savedUser.setPassword("encodedPassword");
        savedUser.setRole("CUSTOMER");

        when(authService.register(any(User.class)))
                .thenReturn(savedUser);

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "test@gmail.com",
                            "password": "Test@123",
                            "role": "CUSTOMER"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email")
                        .value("test@gmail.com"))
                .andExpect(jsonPath("$.role")
                        .value("CUSTOMER"));

        verify(authService).register(any(User.class));
    }

    // 2. Successful login
    @Test
    void testLogin() throws Exception {

        when(authService.login(
                "test@gmail.com", "Test@123"))
                .thenReturn("sample-jwt-token");

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "test@gmail.com",
                            "password": "Test@123"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(content().string("sample-jwt-token"));

        verify(authService).login(
                "test@gmail.com", "Test@123");
    }

    // 3. Duplicate email registration
    @Test
    void testDuplicateEmail() throws Exception {

        when(authService.register(any(User.class)))
                .thenThrow(new IllegalArgumentException(
                        "Email already registered"));

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "test@gmail.com",
                            "password": "Test@123"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(content()
                        .string("Email already registered"));
    }

    // 4. Invalid login credentials
    @Test
    void testInvalidLogin() throws Exception {

        when(authService.login(
                "wrong@gmail.com", "wrong"))
                .thenThrow(new IllegalArgumentException(
                        "Invalid email or password"));

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "wrong@gmail.com",
                            "password": "wrong"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(content()
                        .string("Invalid email or password"));
    }

}
