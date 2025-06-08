package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.service.TripNotificationsService;
import lombok.RequiredArgsConstructor;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.lang.invoke.MethodHandles;

@RestController
@RequestMapping("/api/v1/trips")
@Secured("ROLE_USER")
@RequiredArgsConstructor
public class TripNotificationEndpoint {
    private static final org.slf4j.Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TripNotificationsService tripNotificationsService;

    @GetMapping("/{id}/subscribe")
    @ResponseStatus(HttpStatus.OK)
    @Secured("ROLE_USER")
    public SseEmitter subscribeToTrip(@PathVariable("id") Long id) {
        LOGGER.info("GET /api/v1/trips/{}/subscribe subscribed to trip", id);
        return tripNotificationsService.subscribeToTrip(id);
    }

    @PostMapping("/{id}/subscribe/test")
    @ResponseStatus(HttpStatus.OK)
    @Secured("ROLE_USER")
    public ResponseEntity<String> testSubscription(@PathVariable("id") Long id) {
        tripNotificationsService.sendUpdate(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
