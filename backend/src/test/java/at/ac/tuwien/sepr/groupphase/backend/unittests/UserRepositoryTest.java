package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
public class UserRepositoryTest {
    //THIS IS NOT A REAL REPOSITORY-TEST, SINCE THE REPOSITORY IT TESTS IS CURRENTLY HARDCODED
    @Mock
    private PasswordEncoder passwordEncoder;


    @BeforeEach
    public void setUp() {
        Mockito.when(passwordEncoder.encode("password")).thenReturn("password");
    }

    @Test
    public void UserRepository_findUserByEmail_ReturnsUser() {
        UserRepository userRepository = new UserRepository(passwordEncoder);
        ApplicationUser result = userRepository.findUserByEmail("user@email.com");
        Assertions.assertEquals("user@email.com", result.getEmail());
        Assertions.assertEquals("password", result.getPassword());
        Assertions.assertFalse(result.getAdmin());
    }

    @Test
    public void UserRepository_findUserByEmail_ReturnsAdmin() {
        UserRepository userRepository = new UserRepository(passwordEncoder);
        ApplicationUser result = userRepository.findUserByEmail("admin@email.com");
        Assertions.assertEquals("admin@email.com", result.getEmail());
        Assertions.assertEquals("password", result.getPassword());
        Assertions.assertTrue(result.getAdmin());
    }

    @Test
    public void UserRepository_findUserByEmail_ReturnsNull() {
        UserRepository userRepository = new UserRepository(passwordEncoder);
        ApplicationUser result = userRepository.findUserByEmail("abc");
        Assertions.assertNull(result);
    }


}
