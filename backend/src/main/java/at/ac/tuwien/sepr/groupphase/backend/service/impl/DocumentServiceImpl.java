package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.repository.DocumentRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.DocumentsService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripNotificationsService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import jakarta.validation.ValidationException;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentsService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final DocumentRepository documentRepository;
    private final TripService tripService;
    private final TripNotificationsService notificationsService;

    private void validateDocument(MultipartFile document) throws ValidationException {
        if (document.isEmpty()) {
            throw new ValidationException("File is empty");
        }

        if (document.getOriginalFilename() == null || document.getOriginalFilename().isBlank()) {
            throw new ValidationException("File name is empty");
        }
    }

    @Override
    public void saveTripDocument(@NotNull MultipartFile document, @NotNull Long tripId) throws IOException, AccessDeniedException, NotFoundException {
        tripService.checkGeneralAccess(tripId);
        LOGGER.debug("Saving document {} for trip {}", document.getOriginalFilename(), tripId);
        validateDocument(document);
        documentRepository.saveFile(document, "trips/" + tripId);
        notificationsService.sendNotification(tripId, new TripNotification(TripNotificationType.CREATE, TripNotificationTarget.DOCUMENT));
    }

    @Override
    public void saveLocationDocument(@NotNull MultipartFile document, @NotNull Long tripId, @NotNull Long locationId)
        throws IOException, AccessDeniedException, NotFoundException {
        tripService.checkGeneralAccess(tripId);
        LOGGER.debug("Saving document {} for trip {} and location {}", document.getOriginalFilename(), tripId, locationId);
        validateDocument(document);
        documentRepository.saveFile(document, "trips/" + tripId + "/locations/" + locationId);
        notificationsService.sendNotification(tripId, new TripNotification(TripNotificationType.CREATE, TripNotificationTarget.DOCUMENT));
    }

    @Override
    public void saveTransportationDocument(@NotNull MultipartFile document, @NotNull Long tripId, @NotNull Long transportationId)
        throws IOException, AccessDeniedException, NotFoundException {
        tripService.checkGeneralAccess(tripId);
        LOGGER.debug("Saving document {} for trip {} and transportation {}", document.getOriginalFilename(), tripId, transportationId);
        validateDocument(document);
        documentRepository.saveFile(document, "trips/" + tripId + "/transportations/" + transportationId);
        notificationsService.sendNotification(tripId, new TripNotification(TripNotificationType.CREATE, TripNotificationTarget.DOCUMENT));
    }

    @Override
    public Resource getTripDocumentByName(@NotNull Long tripId, @NotBlank String fileName) throws IOException, AccessDeniedException, NotFoundException {
        tripService.checkGeneralAccess(tripId);
        LOGGER.debug("Getting document {} for trip {}", fileName, tripId);
        return new UrlResource(documentRepository.readFile(fileName, "trips/" + tripId).toURI().toURL());
    }

    @Override
    public Resource getLocationDocumentByName(@NotNull Long tripId, @NotNull Long locationId, @NotBlank String fileName)
        throws IOException, AccessDeniedException, NotFoundException {
        tripService.checkGeneralAccess(tripId);
        LOGGER.debug("Getting document {} for trip {} and location {}", fileName, tripId, locationId);
        return new UrlResource(documentRepository.readFile(fileName, "trips/" + tripId + "/locations/" + locationId).toURI().toURL());
    }

    @Override
    public Resource getTransportationDocumentByName(@NotNull Long tripId, @NotNull Long transportationId, @NotBlank String fileName)
        throws IOException, AccessDeniedException, NotFoundException {
        tripService.checkGeneralAccess(tripId);
        LOGGER.debug("Getting document {} for trip {} and transportation {}", fileName, tripId, transportationId);
        return new UrlResource(documentRepository.readFile(fileName, "trips/" + tripId + "/transportations/" + transportationId).toURI().toURL());
    }

    @Override
    public void deleteTripDocumentByName(@NotNull Long tripId, @NotBlank String filename) throws IOException, AccessDeniedException, NotFoundException {
        tripService.checkGeneralAccess(tripId);
        LOGGER.debug("Deleting document {} for trip {}", filename, tripId);
        documentRepository.deleteFile(filename, "trips/" + tripId);
        notificationsService.sendNotification(tripId, new TripNotification(TripNotificationType.DELETE, TripNotificationTarget.DOCUMENT));

    }

    @Override
    public void deleteLocationDocumentByName(@NotNull Long tripId, @NotNull Long locationId, @NotBlank String filename)
        throws IOException, AccessDeniedException, NotFoundException {
        tripService.checkGeneralAccess(tripId);
        LOGGER.debug("Deleting document {} for trip {} and location {}", filename, tripId, locationId);
        documentRepository.deleteFile(filename, "trips/" + tripId + "/locations/" + locationId);
        notificationsService.sendNotification(tripId, new TripNotification(TripNotificationType.DELETE, TripNotificationTarget.DOCUMENT));
    }

    @Override
    public void deleteTransportationDocumentByName(@NotNull Long tripId, @NotNull Long transportationId, @NotBlank String filename)
        throws IOException, AccessDeniedException, NotFoundException {
        tripService.checkGeneralAccess(tripId);
        LOGGER.debug("Deleting document {} for trip {} and transportation {}", filename, tripId, transportationId);
        documentRepository.deleteFile(filename, "trips/" + tripId + "/transportations/" + transportationId);
        notificationsService.sendNotification(tripId, new TripNotification(TripNotificationType.DELETE, TripNotificationTarget.DOCUMENT));
    }

    @Override
    public List<String> listTripDocuments(@NotNull Long tripId) throws AccessDeniedException, NotFoundException {
        tripService.checkGeneralAccess(tripId);
        LOGGER.debug("Listing documents for trip {}", tripId);
        return documentRepository.listFiles("trips/" + tripId)
            .stream()
            .sorted()
            .toList();
    }

    @Override
    public List<String> listLocationDocuments(@NotNull Long tripId, @NotNull Long locationId) throws AccessDeniedException, NotFoundException {
        tripService.checkGeneralAccess(tripId);
        LOGGER.debug("Listing documents for trip {} and location {}", tripId, locationId);
        return documentRepository.listFiles("trips/" + tripId + "/locations/" + locationId)
            .stream()
            .sorted()
            .toList();
    }

    @Override
    public List<String> listTransportationDocuments(@NotNull Long tripId, @NotNull Long transportationId) throws AccessDeniedException, NotFoundException {
        tripService.checkGeneralAccess(tripId);
        LOGGER.debug("Listing documents for trip {} and transportation {}", tripId, transportationId);
        return documentRepository.listFiles("trips/" + tripId + "/transportations/" + transportationId)
            .stream()
            .sorted()
            .toList();
    }

    @Override
    public void moveLocationDocuments(@NotNull Long tripId, @NotNull Long fromLocationId, @NotNull Long toLocationId)
        throws AccessDeniedException, IOException {
        tripService.checkGeneralAccess(tripId);
        LOGGER.debug("Moving document from location {} to location {} for trip {}", fromLocationId, toLocationId, tripId);
        String fromPath = "trips/" + tripId + "/locations/" + fromLocationId;
        String toPath = "trips/" + tripId + "/locations/" + toLocationId;

        documentRepository.moveFiles(fromPath, toPath);
    }
}
