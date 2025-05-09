package at.ac.tuwien.sepr.groupphase.backend.repository.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.AuthProvider;
import at.ac.tuwien.sepr.groupphase.backend.mapper.UserMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepositoryDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.dto.ApplicationUserRegisterDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.FatalBeanException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.lang.invoke.MethodHandles;

@Repository
public class UserRepositoryJdbcDao implements UserRepositoryDao {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    /**
     * A dependency for accessing and managing data related to the {@link ApplicationUser} entity
     * for common database operations.
     */
    private final UserRepository userRepository;

    /**
     * The UserMapper is responsible for mapping between different user-related DTOs
     * and entity objects.
     */
    private final UserMapper userMapper;

    /**
     * Constructor for UserRepositoryJdbcDao.
     *
     * @param userRepository the UserRepository instance used for accessing user data
     * @param userMapper     the UserMapper instance used for mapping between entities and DTOs
     */
    @Autowired
    public UserRepositoryJdbcDao(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Override
    public ApplicationUser getByEmail(String email) {
        return userRepository.getByEmail(email);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public ApplicationUser createUser(ApplicationUserRegisterDto applicationUserRegisterDto) {
        LOGGER.trace("createUser([username={}, email={}, password=*********])", applicationUserRegisterDto.username(), applicationUserRegisterDto.email());
        ApplicationUser applicationUser;
        try {
            applicationUser = userMapper.toEntity(applicationUserRegisterDto);
            applicationUser.setAuthProvider(AuthProvider.LOCAL);
            userRepository.save(applicationUser);
        } catch (DataIntegrityViolationException e) {
            LOGGER.error("User creation failed due to constraint violation: {}", e.getMessage());
            throw new DataIntegrityViolationException("User with this email or username already exists");
        }

        if (applicationUser.getId() == null) {
            LOGGER.error("User created but no key returned");
            throw new FatalBeanException("User created but no key returned");
        }

        return applicationUser;
    }

    @Override
    public ApplicationUser createOauth2User(ApplicationUser applicationUser) {
        LOGGER.trace("createUser([username={}, email={}, auth Provider={})", applicationUser.getUsername(), applicationUser.getEmail(), applicationUser.getAuthProvider());
        ApplicationUser savedUser;
        try {
            savedUser = userRepository.save(applicationUser);
            if (savedUser.getId() != null) {
                LOGGER.info("UserRepositoryJdbcDao: Successfully saved ApplicationUser. ID: {}, Email: {}", savedUser.getId(), savedUser.getEmail());
            } else {
                LOGGER.error("UserRepositoryJdbcDao: userRepository.save() returned null for email: {}", applicationUser.getEmail());
            }
        } catch (DataIntegrityViolationException e) {
            LOGGER.error("User creation failed due to constraint violation: {}", e.getMessage());
            throw new DataIntegrityViolationException("User with this email or username already exists");
        } catch (Exception e) {
            LOGGER.error("Generic exception during save for email {}: {}", applicationUser.getEmail(), e.getMessage());
            throw e;
        }

        if (savedUser.getId() == null) {
            LOGGER.error("User created but no key returned");
            throw new FatalBeanException("User created but no key returned");
        }
        return savedUser;
    }
}
