package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.service.TripNotificationsService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TripWebsocketNotificationService implements TripNotificationsService {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendNotification(Long tripId, TripNotification payload) {
        messagingTemplate.convertAndSend("/topic/trip." + tripId, payload);
    }
}
