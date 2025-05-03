package at.ac.tuwien.sepr.groupphase.backend.templates;

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles({"test", "generateData"})
public class TemplateRepositoryTest {
    /*
    IF REPOSITORY-CLASSES SHOULD BE TESTED IN ISOLATION BUT WITH ACCESS TO THE DB,
    THIS IS THE TEMPLATE TO USE.
    Using just the @DataJpaTest-Annotation only loads Repository-Connected parts of the Spring Context
    and is therefore more efficient.

    The repository to test is created via @Autowire
    @Autowire
    private MessageRepository messageRepository;

    Then just create Test-Methods with @Test.
     */
}
