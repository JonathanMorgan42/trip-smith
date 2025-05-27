package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.entity.AuthProvider;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.FatalBeanException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.List;

/**
 * This class is used solely for SpringBoots user authentication.
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private static final List<GrantedAuthority> grantedAuthorities = AuthorityUtils.createAuthorityList("ROLE_USER");

    private final UserRepository userRepositoryDao;


    /**
     * Find a user in the context of Spring Security based on the email address.
     * Method name predefined by SpringBoot.
     *
     * @param email the email address
     * @return a Spring Security user
     * @throws UsernameNotFoundException is thrown if the specified user does not exists
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        LOGGER.debug("loadUserByUsername({})", email);
        User user = userRepositoryDao.getByEmail(email);

        if (user == null) {
            throw new UsernameNotFoundException("User with email address " + email + " not found");
        }

        if (user.getAuthProvider() == AuthProvider.LOCAL) {
            return new org.springframework.security.core.userdetails.User(user.getEmail(), user.getPasswordHash(), grantedAuthorities);
        } else if (user.getAuthProvider() == AuthProvider.GOOGLE) {
            return new org.springframework.security.core.userdetails.User(user.getEmail(), "OAUTH2_USER", grantedAuthorities);
        } else {
            throw new FatalBeanException("AuthProvider " + user.getAuthProvider() + " not supported by UserDetailsServiceImpl.loadUserByUsername(String email");
        }
    }
}
