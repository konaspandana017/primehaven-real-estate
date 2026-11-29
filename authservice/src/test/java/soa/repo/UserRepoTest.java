
package soa.repo;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import soa.model.User;

@DataJpaTest
class UserRepoTest {

    @Autowired
    private UserRepo userRepo;

    private User createUser() {

        User user = new User();

        user.setName("Test User");
        user.setEmail("test@gmail.com");
        user.setPassword("encodedPassword");
        user.setRole("CUSTOMER");

        return user;
    }

    // 1. Save user
    @Test
    void testSaveUser() {

        User saved = userRepo.save(createUser());

        assertNotNull(saved.getUserId());
        assertEquals("test@gmail.com", saved.getEmail());
    }

    // 2. Find user by email
    @Test
    void testFindByEmail() {

        userRepo.save(createUser());

        Optional<User> result =
                userRepo.findByEmail("test@gmail.com");

        assertTrue(result.isPresent());
        assertEquals("test@gmail.com", result.get().getEmail());
    }

    // 3. Find user by invalid email
    @Test
    void testFindByInvalidEmail() {

        Optional<User> result =
                userRepo.findByEmail("wrong@gmail.com");

        assertTrue(result.isEmpty());
    }

    // 4. Check email exists
    @Test
    void testExistsByEmail() {

        userRepo.save(createUser());

        assertTrue(userRepo.existsByEmail("test@gmail.com"));
    }

    // 5. Check email does not exist
    @Test
    void testEmailDoesNotExist() {

        assertFalse(userRepo.existsByEmail("wrong@gmail.com"));
    }

    // 6. Find all users
    @Test
    void testFindAllUsers() {

        userRepo.save(createUser());

        List<User> result = userRepo.findAll();

        assertEquals(1, result.size());
    }

    // 7. Delete user
    @Test
    void testDeleteUser() {

        User saved = userRepo.save(createUser());

        userRepo.deleteById(saved.getUserId());

        assertFalse(userRepo.findById(saved.getUserId()).isPresent());
    }
}
