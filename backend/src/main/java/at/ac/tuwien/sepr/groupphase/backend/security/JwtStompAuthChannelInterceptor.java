package at.ac.tuwien.sepr.groupphase.backend.security;


import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtStompAuthChannelInterceptor implements ChannelInterceptor {
    private final SecurityProperties securityProperties;

    @Override
    public Message<?> preSend(@Nonnull Message<?> message, @Nonnull MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        System.out.println(message.getHeaders().toString());
        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String authHeader = accessor.getFirstNativeHeader("Authorization");


            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                try {
                    byte[] signingKey = securityProperties.getJwtSecret().getBytes();
                    String token = authHeader.substring(7);
                    Claims claims = Jwts.parser().verifyWith(Keys.hmacShaKeyFor(signingKey)).build()
                        .parseSignedClaims(token.replace(securityProperties.getAuthTokenPrefix(), ""))
                        .getPayload();

                    String username = claims.getSubject();

                    List<SimpleGrantedAuthority> authorities = ((List<?>) claims
                        .get("rol")).stream()
                        .map(authority -> new SimpleGrantedAuthority((String) authority))
                        .toList();

                    if (username == null || username.isEmpty()) {
                        throw new IllegalArgumentException("Token contains no user");
                    }

                    MDC.put("u", username);

                    UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(username, null, authorities);

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    accessor.setUser(authentication); // important for user destination resolution
                } catch (Exception ex) {
                    throw new IllegalArgumentException("Invalid JWT in WebSocket CONNECT", ex);
                }
            }
        }

        return message;
    }
}
