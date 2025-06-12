package at.ac.tuwien.sepr.groupphase.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.socket.EnableWebSocketSecurity;
import org.springframework.security.messaging.access.intercept.MessageMatcherDelegatingAuthorizationManager;

@Configuration
@EnableWebSocketSecurity
public class SocketSecurityConfig {
    @Bean
    AuthorizationManager<Message<?>> messageAuthorizationManager(
        MessageMatcherDelegatingAuthorizationManager.Builder messages) {

        return messages
            .nullDestMatcher().permitAll() // Allow non-STOMP messages like CONNECT/DISCONNECT
            .simpSubscribeDestMatchers("/topic/**").hasRole("USER") // Secure subscriptions
            .simpDestMatchers("/app/**").hasRole("USER") // Secure message-sending
            .anyMessage().denyAll()
            .build();
    }

    @Bean
    public ChannelInterceptor csrfChannelInterceptor() {
        //disabling csrf check
        return new ChannelInterceptor() {
        };
    }
}

