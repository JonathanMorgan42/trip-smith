package at.ac.tuwien.sepr.groupphase.backend.integrationtest;


import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import at.ac.tuwien.sepr.groupphase.backend.config.websockets.WebSocketConfig;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtStompAuthChannelInterceptor;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripNotification;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripNotificationTarget;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripNotificationType;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripWebsocketNotificationService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;
import java.util.Date;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import({WebSocketConfig.class, JwtStompAuthChannelInterceptor.class, SecurityProperties.class})
@ActiveProfiles({"test", "generateData"})
@Transactional
class TripNotificationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private SecurityProperties securityProperties;

    @Autowired
    private TripWebsocketNotificationService notificationsService;

    private WebSocketStompClient stompClient;

    private String jwtToken;

    @BeforeEach
    void setup() {
        stompClient = new WebSocketStompClient(new StandardWebSocketClient());
        stompClient.setMessageConverter(new MappingJackson2MessageConverter());

        // Optional: Avoid warning about scheduling tasks
        ThreadPoolTaskScheduler taskScheduler = new ThreadPoolTaskScheduler();
        taskScheduler.afterPropertiesSet();
        stompClient.setTaskScheduler(taskScheduler);

        jwtToken = generateTestJwt("test1@test.test", List.of("ROLE_USER"));
    }

    @AfterEach
    void tearDown() {
        if (stompClient != null) {
            stompClient.stop();
        }
    }

    private String generateTestJwt(String username, List<String> roles) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + 1000 * 60 * 60); // 1 hour
        return Jwts.builder()
            .setSubject(username)
            .claim("rol", roles)
            .setIssuedAt(now)
            .setExpiration(expiry)
            .signWith(SignatureAlgorithm.HS256, securityProperties.getJwtSecret().getBytes())
            .compact();
    }

    private StompSession connectWithJwt() throws Exception {
        String url = "ws://localhost:" + port + "/ws";
        WebSocketHttpHeaders handshakeHeaders = new WebSocketHttpHeaders();
        StompHeaders connectHeaders = new StompHeaders();
        connectHeaders.add("Authorization", "Bearer " + jwtToken);

        CompletableFuture<StompSession> future = stompClient.connectAsync(
            url,
            handshakeHeaders,
            connectHeaders,
            new StompSessionHandlerAdapter() {
            }
        );
        return future.get(3, TimeUnit.SECONDS);
    }

    @RepeatedTest(100)
    void websocketConnectionWithAuthorization_receivesMessage() throws Exception {
        StompSession session = connectWithJwt();
        TripNotification notification = new TripNotification(TripNotificationType.UPDATE, TripNotificationTarget.LOCATION);

        BlockingQueue<TripNotification> blockingQueue = new LinkedBlockingQueue<>();

        session.subscribe("/topic/trip.1", new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return TripNotification.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                blockingQueue.offer((TripNotification) payload);
            }
        });

        // there is no other way to wait for the subscription to be finished, as with simple messaging broker no receipts are send,
        // so the subscription itself does not know when the connection is established
        Thread.sleep(250);
        notificationsService.sendNotification(1L, notification);

        TripNotification message = blockingQueue.poll(5, TimeUnit.SECONDS);
        assertThat(message).isEqualTo(notification);
    }


    @Test
    void subscriptionToProtectedTopicWithoutAuthorizationIsRejected() throws Exception {
        CountDownLatch errorLatch = new CountDownLatch(1);
        AtomicReference<Throwable> transportError = new AtomicReference<>();
        AtomicReference<StompHeaders> errorHeaders = new AtomicReference<>();
        AtomicReference<Object> errorPayload = new AtomicReference<>();

        StompSessionHandlerAdapter sessionHandler = new StompSessionHandlerAdapter() {
            @Override
            public void handleException(StompSession session, StompCommand command, StompHeaders headers, byte[] payload, Throwable exception) {
                System.out.println("STOMP error: " + exception);
                transportError.set(exception);
                errorLatch.countDown();
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                // ERROR frames are routed here
                System.out.println("STOMP error frame: " + headers + ", " + payload);
                errorHeaders.set(headers);
                errorPayload.set(payload);
                errorLatch.countDown();
            }

            @Override
            public void handleTransportError(StompSession session, Throwable exception) {
                System.out.println("Transport error: " + exception);
                transportError.set(exception);
                errorLatch.countDown();
            }
        };

        // Connect without JWT
        StompSession session = stompClient.connectAsync(
            "ws://localhost:" + port + "/ws",
            new WebSocketHttpHeaders(),
            new StompHeaders(),
            sessionHandler
        ).get(1, TimeUnit.SECONDS);

        // Try to subscribe to protected topic
        session.subscribe("/topic/trip.2", new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return TripNotification.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                // Should never be called in this test
                System.out.println("Unexpected message: " + payload);
            }
        });

        // Wait for error or timeout
        boolean errorReceived = errorLatch.await(2, TimeUnit.SECONDS);

        assertThat(errorReceived).isTrue();
    }

}
