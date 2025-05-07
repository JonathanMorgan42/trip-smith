package at.ac.tuwien.sepr.groupphase.backend.templates;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class TemplateIsolatedUnitTest {
    /*
    HERE IS A TEMPLATE FOR UNIT-TESTS IN WHICH ALL DEPENDENCIES TO OTHER CLASSES
    ARE MOCKED. FOR SUCH TESTS, THE SPRING CONTEXT IS NOT LOADED, SINCE IT IS NOT NECESSARY
    AND WITHOUT IT THE TESTS ARE FASTER. MOCKITO IS USED FOR INJECTION INSTEAD.

    First, all dependencies of the class are declared with @Mock.
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtTokenizer jwtTokenizer;

    Then the class which should be tested is declared here
    It is important to declare the concrete class and add @InjectMocks
    so that the Mocks of the dependencies are injected.
    @InjectMocks
    CustomUserDetailService userService;


    Now a new test method is created with @Test.
    In this method all calls to the mocked dependencies must be caught.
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
