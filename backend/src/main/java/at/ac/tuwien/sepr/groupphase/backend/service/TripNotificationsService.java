package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripNotification;

public interface TripNotificationsService {

    /**
     * Sends a notification related to a specific trip.
     * The notification payload contains details about the event that occurred.
     *
     * @param tripId The ID of the trip to which the notification pertains.
     * @param notification The {@link TripNotification} object containing the details of the notification.
     */
    void sendNotification(Long tripId, TripNotification notification);
}
