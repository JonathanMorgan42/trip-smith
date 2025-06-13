package at.ac.tuwien.sepr.groupphase.backend.unittests;

import at.ac.tuwien.sepr.groupphase.backend.repository.impl.FileSystemDocumentRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.DocumentsService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripNotificationsService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.DocumentServiceImpl;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripNotification;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripNotificationTarget;
import at.ac.tuwien.sepr.groupphase.backend.service.impl.TripNotificationType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DocumentService {

    @Mock
    private FileSystemDocumentRepository documentRepository;
    @Mock
    private TripService tripService;
    @Mock
    private TripNotificationsService notificationsService;
    @Mock
    private MultipartFile document;

    @InjectMocks
    private DocumentServiceImpl documentsService;

    @Test
    void saveTripDocument_shouldCallSendNotification() throws Exception {
        Long tripId = 42L;

        // Arrange
        when(document.getOriginalFilename()).thenReturn("b.pdf");

        // Act
        documentsService.saveTripDocument(document, tripId);

        // Assert
        verify(notificationsService, times(1))
            .sendNotification(eq(tripId), any(TripNotification.class));

        ArgumentCaptor<TripNotification> captor = ArgumentCaptor.forClass(TripNotification.class);
        verify(notificationsService).sendNotification(eq(tripId), captor.capture());

        TripNotification notification = captor.getValue();
        assertEquals(TripNotificationType.CREATE, notification.type());
        assertEquals(TripNotificationTarget.DOCUMENT, notification.target());
    }

    @Test
    void saveLocationDocument_shouldCallSendNotification() throws Exception {
        Long tripId = 42L;
        Long locationId = 42L;

        // Arrange
        when(document.getOriginalFilename()).thenReturn("a.pdf");

        // Act
        documentsService.saveLocationDocument(document, tripId, locationId );

        // Assert
        verify(notificationsService, times(1))
            .sendNotification(eq(tripId), any(TripNotification.class));

        ArgumentCaptor<TripNotification> captor = ArgumentCaptor.forClass(TripNotification.class);
        verify(notificationsService).sendNotification(eq(tripId), captor.capture());

        TripNotification notification = captor.getValue();
        assertEquals(TripNotificationType.CREATE, notification.type());
        assertEquals(TripNotificationTarget.DOCUMENT, notification.target());
    }

    @Test
    void deleteLocationDocument_shouldCallSendNotification() throws Exception {
        Long tripId = 42L;
        Long locationId = 42L;

        // Act
        documentsService.deleteLocationDocumentByName(tripId, locationId, "cool.pdf" );

        // Assert
        verify(notificationsService, times(1))
            .sendNotification(eq(tripId), any(TripNotification.class));

        ArgumentCaptor<TripNotification> captor = ArgumentCaptor.forClass(TripNotification.class);
        verify(notificationsService).sendNotification(eq(tripId), captor.capture());

        TripNotification notification = captor.getValue();
        assertEquals(TripNotificationType.DELETE, notification.type());
        assertEquals(TripNotificationTarget.DOCUMENT, notification.target());
    }

    @Test
    void deleteTripDocument_shouldCallSendNotification() throws Exception {
        Long tripId = 42L;
        // Act
        documentsService.deleteTripDocumentByName(tripId, "cooler.pdf" );

        // Assert
        verify(notificationsService, times(1))
            .sendNotification(eq(tripId), any(TripNotification.class));

        ArgumentCaptor<TripNotification> captor = ArgumentCaptor.forClass(TripNotification.class);
        verify(notificationsService).sendNotification(eq(tripId), captor.capture());

        TripNotification notification = captor.getValue();
        assertEquals(TripNotificationType.DELETE, notification.type());
        assertEquals(TripNotificationTarget.DOCUMENT, notification.target());
    }
}
