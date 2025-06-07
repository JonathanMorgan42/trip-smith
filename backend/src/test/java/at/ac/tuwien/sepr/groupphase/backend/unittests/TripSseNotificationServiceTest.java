package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.service.TripNotificationsService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripSseNotificationsService;
import at.ac.tuwien.sepr.groupphase.backend.utils.TripBuilders;
import com.google.common.util.concurrent.MoreExecutors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TripSseNotificationServiceTest {

    @Mock
    TripService tripService;

    private TripNotificationsService service;
    private AtomicReference<TestEmitter> currentEmitter;
    private Long tripId = 42L;

    @BeforeEach
    void setup() {
        // Guava direct executor: runs everything synchronously
        ExecutorService directExecutor = MoreExecutors.newDirectExecutorService();

        currentEmitter = new AtomicReference<>();
        Supplier<SseEmitter> emitterSupplier = () -> {
            TestEmitter emitter = spy(new TestEmitter());
            currentEmitter.set(emitter);
            return emitter;
        };

        service = new TripSseNotificationsService(tripService, directExecutor, emitterSupplier);
        when(tripService.getTripById(tripId)).thenReturn(TripBuilders.defaultTripDetailDto().build());
    }

    @Test
    void subscribeToTrip_validParams_sendsConnectedEvent() throws Exception {

        SseEmitter emitter = service.subscribeToTrip(tripId);

        assertThat(emitter).isInstanceOf(TestEmitter.class);
        TestEmitter testEmitter = (TestEmitter) emitter;
        assertThat(testEmitter.sentEvents).containsExactly("connected");
    }

    @Test
    @MockitoSettings(strictness = Strictness.LENIENT) //else test fails with unnecessary stub, but I rather do this than have the same stub duplicated x times for all other tests
    void subscribeToTrip_tripNotFound_throws() {
        doThrow(new NotFoundException("not found")).when(tripService).getTripById(tripId);

        assertThatThrownBy(() -> service.subscribeToTrip(tripId))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void sendUpdate_oneEmitter_eventSent() throws Exception {
        SseEmitter emitter = service.subscribeToTrip(tripId);
        TestEmitter testEmitter = currentEmitter.get();

        service.sendUpdate(tripId);

        assertThat(testEmitter.sentEvents).contains("connected", "update");
    }

    @Test
    void sendUpdate_multipleEmitters_eventsSent() throws Exception {
        when(tripService.getTripById(tripId)).thenReturn(TripBuilders.defaultTripDetailDto().build());

        service.subscribeToTrip(tripId);
        TestEmitter testEmitter1 = currentEmitter.get();
        service.subscribeToTrip(tripId);
        TestEmitter testEmitter2 = currentEmitter.get();

        service.sendUpdate(tripId);

        assertThat(testEmitter1.sentEvents).contains("connected", "update");
        assertThat(testEmitter2.sentEvents).contains("connected", "update");
    }

    @Test
    void sendUpdate_emittersOfOtherTrip_notAffected() throws Exception {
        Long tripId2 = 11L;
        when(tripService.getTripById(tripId)).thenReturn(TripBuilders.defaultTripDetailDto().build());


        service.subscribeToTrip(tripId);
        TestEmitter emitter1 = currentEmitter.get();
        service.subscribeToTrip(tripId2);
        TestEmitter emitter2 = currentEmitter.get();

        service.sendUpdate(tripId);

        assertThat(emitter1.sentEvents).contains("connected", "update");
        assertThat(emitter2.sentEvents).containsExactly("connected");
    }

    @Test
    void sendUpdate_emitterOnError_isRemoved() {
        service.subscribeToTrip(tripId);
        TestEmitter emitter = currentEmitter.get();
        emitter.throwOnSend = true; // Simulate failure

        // The update should cause removal due to IOException
        service.sendUpdate(tripId);

        // If you send another update, no more exception is thrown, as emitter is removed
        assertThatCode(() -> service.sendUpdate(tripId)).doesNotThrowAnyException();
    }

    @Test
    void subscribeToTrip_emitterOnCompletion_removedAndNoLongerUpdated() {
        service.subscribeToTrip(tripId);
        TestEmitter emitter = currentEmitter.get();

        emitter.complete(); // simulate completion

        service.sendUpdate(tripId);

        // Should not get update event after completion
        assertThat(emitter.sentEvents).containsExactly("connected");
    }

    @Test
    void removeTrip_clearsEmitters() {
        service.subscribeToTrip(tripId);
        TestEmitter emitter = currentEmitter.get();
        emitter.throwOnSend = true;

        // Remove the trip
        service.removeTrip(tripId);

        // Should not throw
        assertThatCode(() -> service.sendUpdate(tripId)).doesNotThrowAnyException();
        assertThat(emitter.sentEvents).containsExactly("connected");
    }


    static class TestEmitter extends SseEmitter {
        final CopyOnWriteArrayList<String> sentEvents = new CopyOnWriteArrayList<>();
        boolean completed = false;
        boolean errored = false;
        boolean timeout = false;
        boolean throwOnSend = false;
        Runnable onCompletion;

        public TestEmitter() {
            super(0L);
        }

        @Override
        public void send(SseEventBuilder builder) throws IOException {
            if (throwOnSend) {
                throw new IOException("send failed");
            }
            try {
                Optional<String> event = builder.build().stream().map(data -> data.getData().toString()).filter(s -> !s.isBlank()).findFirst();
                event.ifPresent(e -> sentEvents.add(mapEventStringToEventName(e)));
            } catch (Exception e) {
                throw new IOException(e);
            }
        }

        @Override
        public void complete() {
            this.completed = true;
            onCompletion.run();
        }

        @Override
        public void onCompletion(Runnable callback) {
            onCompletion = callback;
        }

        @Override
        public void completeWithError(Throwable ex) {
            errored = true;
            super.completeWithError(ex);
        }

        private String mapEventStringToEventName(String event) {
            return event.split("event:")[1].strip();
        }
    }
}
