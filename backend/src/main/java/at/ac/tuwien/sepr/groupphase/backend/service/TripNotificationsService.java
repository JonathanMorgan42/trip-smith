package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripNotification;

public interface TripNotificationsService {
    void sendNotification(Long tripId, TripNotification notification);
}
