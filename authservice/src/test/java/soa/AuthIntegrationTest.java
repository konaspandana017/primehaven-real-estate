
package soa;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // 1. Register a new user
    @Test
    void testRegisterUser() throws Exception {

        String userJson = """
            {
                "name": "Hemanth",
                "email": "hemanth.integration2026@test.com",
                "password": "password123"
            }
            """;

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(userJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").exists())
                .andExpect(jsonPath("$.name").value("Hemanth"))
                .andExpect(jsonPath("$.email").value("hemanth.integration2026@test.com"))
                .andExpect(jsonPath("$.role").value("CUSTOMER"));
    }

    // 2. Register with an explicitly supplied role
    @Test
    void testRegisterWithRole() throws Exception {

        String userJson = """
            {
                "name": "Agent",
                "email": "agent.integration2026@test.com",
                "password": "password123",
                "role": "AGENT"
            }
            """;

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(userJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("AGENT"));
    }

    // 3. Reject duplicate email
    @Test
    void testDuplicateEmailRegistration() throws Exception {

        String userJson = """
            {
                "name": "Hemanth",
                "email": "duplicate@test.com",
                "password": "password123"
            }
            """;

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(userJson))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(userJson))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Email already registered"));
    }

    // 4. Login with valid credentials
    @Test
    void testLoginWithValidCredentials() throws Exception {

        String userJson = """
            {
                "name": "Hemanth",
                "email": "login@test.com",
                "password": "password123"
            }
            """;

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(userJson))
                .andExpect(status().isCreated());

        String loginJson = """
            {
                "email": "login@test.com",
                "password": "password123"
            }
            """;

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        org.hamcrest.Matchers.not("")));
    }

    // 5. Login with incorrect password
    @Test
    void testLoginWithWrongPassword() throws Exception {

        String userJson = """
            {
                "name": "Hemanth",
                "email": "wrongpass@test.com",
                "password": "password123"
            }
            """;

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(userJson))
                .andExpect(status().isCreated());

        String loginJson = """
            {
                "email": "wrongpass@test.com",
                "password": "wrongpassword"
            }
            """;

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid email or password"));
    }

    // 6. Login with an unregistered email
    @Test
    void testLoginWithUnknownEmail() throws Exception {

        String loginJson = """
            {
                "email": "unknown@test.com",
                "password": "password123"
            }
            """;

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid email or password"));
    }
}
