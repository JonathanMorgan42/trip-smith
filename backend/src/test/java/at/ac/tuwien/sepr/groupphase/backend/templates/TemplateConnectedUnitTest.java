package at.ac.tuwien.sepr.groupphase.backend.templates;

import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles({"test", "generateData"})
public class TemplateConnectedUnitTest {
    /*
    HERE IS A TEMPLATE FOR UNIT-TESTS IN WHICH NOT ALL DEPENDENCIES TO OTHER CLASSES
    ARE MOCKED. FOR SUCH TESTS, THE SPRING CONTEXT IS NOT LOADED, SINCE IT IS NOT NECESSARY
    AND WITHOUT IT THE TESTS ARE FASTER. INSTEAD, MOCKITO IS USED.

    The class that should be tested is inserted via @Autowired
    @Autowired
    private UserService userService;


    Dependencies that should be mocked (it is possible that some should be mocked and others not)
    are declared with @MockBean
    @MockBean
    private UserRepository userRepository;

    In this method all calls to the mocked dependencies must be caught like in the pure Mockito-tests.
    This is done with Mockito.when(call).thenReturn(answer), and so every time "call" is called,
    answer is returned.

    @Test
    public void UserService_loadUserByUsername_success() {
        ApplicationUser applicationUser = new ApplicationUser("admin", "abc", true);
        Mockito.when(userRepository.findUserByEmail("admin")).thenReturn(applicationUser);


        UserDetails result = userService.loadUserByUsername("admin");
        assertEquals("admin", result.getUsername());
        assertEquals("abc", result.getPassword());
        assertTrue(AuthorityUtils.authorityListToSet(result.getAuthorities()).contains("ROLE_ADMIN"));
        assertTrue(AuthorityUtils.authorityListToSet(result.getAuthorities()).contains("ROLE_USER"));
    }
     */
}
