package at.ac.tuwien.sepr.groupphase.backend.security.oauth;

import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.entity.AuthProvider;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.lang.invoke.MethodHandles;
import java.util.Map;


@Service
public class OidcUserService extends org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private UserService userService;
    private final UserRepository userRepository;

    public OidcUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Autowired
    public void setUserService(@Lazy UserService userService) {
        this.userService = userService;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);

        Map<String, Object> attributes = oidcUser.getAttributes();
        String email = (String) attributes.get("email");
        if (email == null || email.isBlank()) {
            LOGGER.error("Email not found in OIDC user attributes: {}", attributes);
            throw new OAuth2AuthenticationException(new OAuth2Error("invalid_user_info"), "Email not provided by OIDC provider");
        }

        ApplicationUser appUser;
        try {
            appUser = userService.findApplicationUserByEmail(email);
            LOGGER.info("CustomOidcUserService: Found existing user {}", email);
        } catch (NotFoundException e) {
            LOGGER.info("CustomOidcUserService: No local user for {}, creating new one", email);
            ApplicationUser toCreate = new ApplicationUser();
            toCreate.setEmail(email);
            String name = (String) attributes.get("name");
            toCreate.setUsername(name != null ? name : email);
            toCreate.setAuthProvider(AuthProvider.valueOf(userRequest.getClientRegistration().getRegistrationId().toUpperCase()));
            toCreate.setPassword(null);
            userService.createOauthUser(toCreate);

            appUser = userRepository.getByEmail(email);
            if (appUser == null) {
                throw new OAuth2AuthenticationException(new OAuth2Error("user_creation_failed"),
                    "Could not fetch newly created OAuth user " + email);
            }
            LOGGER.info("CustomOidcUserService: Created user {} with ID {}", email, appUser.getId());
        }


        String userNameAttrKey = userRequest.getClientRegistration()
            .getProviderDetails()
            .getUserInfoEndpoint()
            .getUserNameAttributeName();

        return new DefaultOidcUser(
            oidcUser.getAuthorities(),
            oidcUser.getIdToken(),
            oidcUser.getUserInfo(),
            userNameAttrKey
        );
    }
}
