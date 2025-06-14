package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.service.TripNotificationsService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripNotification;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripNotificationTarget;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripNotificationType;
import lombok.RequiredArgsConstructor;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;

@RestController
@RequestMapping("/api/v1/trips")
@Secured("ROLE_USER")
@RequiredArgsConstructor
public class TripNotificationEndpoint {
    private static final org.slf4j.Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TripNotificationsService tripNotificationsService;

    @PostMapping("/{id}/subscribe/test")
    @ResponseStatus(HttpStatus.OK)
    @Secured("ROLE_USER")
    public ResponseEntity<String> testSubscription(@PathVariable("id") Long id) {
        tripNotificationsService.sendNotification(id, new TripNotification(TripNotificationType.UPDATE, TripNotificationTarget.LOCATION));
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
