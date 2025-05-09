package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.AuthProvider;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepositoryDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.List;

/**
 * This class is used solely for user authentication.
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    // TODO: which authorities should be assigned to a user?
    private static final List<GrantedAuthority> grantedAuthorities = AuthorityUtils.createAuthorityList("ROLE_USER");

    private final UserRepositoryDao userRepositoryDao;

    public UserDetailsServiceImpl(UserRepositoryDao userRepositoryDao) {
        this.userRepositoryDao = userRepositoryDao;
    }

    /**
     * Find a user in the context of Spring Security based on the email address.
     *
     * @param email the email address
     * @return a Spring Security user
     * @throws UsernameNotFoundException is thrown if the specified user does not exists
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        LOGGER.debug("loadUserByUsername({})", email);
        try {
            ApplicationUser applicationUser = userRepositoryDao.getByEmail(email);
            if (applicationUser.getAuthProvider() == AuthProvider.LOCAL) {
                return new org.springframework.security.core.userdetails.User(applicationUser.getEmail(), applicationUser.getPassword(), grantedAuthorities);
            } else if (applicationUser.getAuthProvider() == AuthProvider.GOOGLE) {
                return new org.springframework.security.core.userdetails.User(applicationUser.getEmail(), "OAUTH2_USER", grantedAuthorities);
            } else {
                throw new NotFoundException(applicationUser.getEmail());
            }
        } catch (NotFoundException e) {
            throw new UsernameNotFoundException(e.getMessage(), e);
        }
    }
}
