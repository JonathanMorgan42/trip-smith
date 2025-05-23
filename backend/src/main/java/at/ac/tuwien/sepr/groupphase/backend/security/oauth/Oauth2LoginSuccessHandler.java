package at.ac.tuwien.sepr.groupphase.backend.security.oauth;

import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.List;

@Component
public class Oauth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final JwtTokenizer jwtTokenizer;
    private final UserDetailsService userDetailsService;
    private final String frontendRedirectUrl;

    public Oauth2LoginSuccessHandler(JwtTokenizer jwtTokenizer, UserDetailsService userDetailsService,
                                     @Value("${app.oauth2.frontend-redirect-url}") String frontendRedirectUrl) {
        this.jwtTokenizer = jwtTokenizer;
        this.userDetailsService = userDetailsService;
        this.frontendRedirectUrl = frontendRedirectUrl;

    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
        throws IOException, ServletException {
        if (response.isCommitted()) {
            LOGGER.debug("Response has already been committed. Unable to redirect.");
            return;
        }

        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        String email = oauthUser.getAttribute("email");

        if (email == null || email.isEmpty()) {
            LOGGER.error("Email not found in OAuth2User attributes after successful authentication: {}", oauthUser.getAttributes());
            String errorRedirectUrl = UriComponentsBuilder.fromUriString(this.frontendRedirectUrl)
                .replaceQuery(null)
                .queryParam("error", "OAuthAuthenticationError")
                .queryParam("message", "Email not provided by provider")
                .build().toUriString();
            getRedirectStrategy().sendRedirect(request, response, errorRedirectUrl);
            return;
        }

        LOGGER.info("OAuth2 login successful for email via CustomOAuth2LoginSuccessHandler: {}", email);


        List<String> roles = userDetailsService.loadUserByUsername(email)
            .getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .toList();

        String appToken = jwtTokenizer.getAuthToken(email, roles);

        String targetUrl = UriComponentsBuilder.fromUriString(this.frontendRedirectUrl)
            .build().toUriString() + "?token=" + appToken;

        LOGGER.info("Redirecting OAuth user {} to frontend via CustomOAuth2LoginSuccessHandler: {}", email, targetUrl);
        clearAuthenticationAttributes(request);
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}