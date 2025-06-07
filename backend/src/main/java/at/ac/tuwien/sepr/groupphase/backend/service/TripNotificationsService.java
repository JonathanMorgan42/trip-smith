package at.ac.tuwien.sepr.groupphase.backend.service;

import org.springframework.security.core.context.SecurityContext;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface TripNotificationsService {
    SseEmitter subscribeToTrip(Long tripId, SecurityContext securityContext);

    void sendUpdate(Long tripId);

    void removeTrip(Long tripId);
}
