package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.service.TripNotificationsService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class TripSseNotificationsService implements TripNotificationsService {

    private final TripService tripService;
    private final ConcurrentMap<Long, List<SseEmitter>> emitters = new ConcurrentHashMap<>();
    private final ExecutorService executor;
    private final Supplier<SseEmitter> emitterFactory;

    @Autowired
    public TripSseNotificationsService(TripService tripService, ExecutorService executor) {
        this(tripService, executor, () -> new SseEmitter(0L));
    }

    @Override
    public SseEmitter subscribeToTrip(Long tripId) throws NotFoundException, AccessDeniedException {
        tripService.checkGeneralAccess(tripId); // will throw not found if no trip is found or access denied when user is not in trip
        SseEmitter emitter = emitterFactory.get();
        List<SseEmitter> tripEmittersList = emitters.getOrDefault(tripId, new CopyOnWriteArrayList<>());
        tripEmittersList.add(emitter);

        emitter.onCompletion(() -> {
            tripEmittersList.remove(emitter);
        });
        emitter.onTimeout(() -> tripEmittersList.remove(emitter));
        emitter.onError(ignored -> tripEmittersList.remove(emitter));
        executor.execute(() -> {
            try {
                emitter.send(SseEmitter.event().name("connected"));
            } catch (IOException e) {
                emitter.completeWithError(e);
            }
        });


        emitters.put(tripId, tripEmittersList);
        return emitter;
    }

    @Override
    public void sendUpdate(Long tripId) {
        tripService.getTripById(tripId); // will throw not found if no trip is found
        List<SseEmitter> tripEmittersList = emitters.getOrDefault(tripId, new CopyOnWriteArrayList<>());
        for (SseEmitter emitter : tripEmittersList) {
            try {
                emitter.send(SseEmitter.event().name("update"));
            } catch (IOException e) {
                tripEmittersList.remove(emitter); // Remove dead emitters
            }
        }
    }

    @Override
    public void removeTrip(Long tripId) {
        emitters.remove(tripId);
    }
}
