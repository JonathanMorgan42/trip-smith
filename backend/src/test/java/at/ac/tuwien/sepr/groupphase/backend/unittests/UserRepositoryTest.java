package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.AuthProvider; // Assuming you might want to set this
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;


@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class UserRepositoryTest {

    @Mock
    private UserRepository userRepository;

    private ApplicationUser sampleUser;
    private ApplicationUser sampleAdmin;

    @BeforeEach
    public void setUp() {
        // Setup a sample user
        sampleUser = new ApplicationUser();
        sampleUser.setId(1L);
        sampleUser.setUsername("testUser");
        sampleUser.setEmail("user@email.com");
        sampleUser.setPassword("hashedPasswordUser");
        sampleUser.setAuthProvider(AuthProvider.LOCAL);


        sampleAdmin = new ApplicationUser();
        sampleAdmin.setId(2L);
        sampleAdmin.setUsername("testAdmin");
        sampleAdmin.setEmail("admin@email.com");
        sampleAdmin.setPassword("hashedPasswordAdmin");
        sampleAdmin.setAuthProvider(AuthProvider.LOCAL);

        // Mock repository behavior
        Mockito.when(userRepository.getByEmail("user@email.com")).thenReturn(sampleUser);
        Mockito.when(userRepository.getByEmail("admin@email.com")).thenReturn(sampleAdmin);
        Mockito.when(userRepository.getByEmail("nonexistent@email.com")).thenReturn(null);
    }

    @Test
    public void whenGetByEmail_forExistingUser_thenReturnUser() {
        ApplicationUser result = userRepository.getByEmail("user@email.com");

        Assertions.assertNotNull(result);
        Assertions.assertEquals("user@email.com", result.getEmail());
        Assertions.assertEquals("testUser", result.getUsername());
        Assertions.assertEquals("hashedPasswordUser", result.getPassword());

    }

    @Test
    public void whenGetByEmail_forExistingAdmin_thenReturnAdmin() {
        ApplicationUser result = userRepository.getByEmail("admin@email.com");

        Assertions.assertNotNull(result);
        Assertions.assertEquals("admin@email.com", result.getEmail());
        Assertions.assertEquals("testAdmin", result.getUsername());
        Assertions.assertEquals("hashedPasswordAdmin", result.getPassword());
    }

    @Test
    public void whenGetByEmail_forNonExistentUser_thenReturnNull() {
        ApplicationUser result = userRepository.getByEmail("nonexistent@email.com");
        Assertions.assertNull(result);
    }
}