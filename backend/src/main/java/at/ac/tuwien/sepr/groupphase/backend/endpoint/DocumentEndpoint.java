package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.service.DocumentsService;
import lombok.RequiredArgsConstructor;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.Collection;
import java.util.List;

@RestController
@RequestMapping("/api/v1/documents")
@Secured("ROLE_USER")
@RequiredArgsConstructor
public class DocumentEndpoint {
    private static final org.slf4j.Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private final DocumentsService documentsService;

    @PostMapping(path = "/trips/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.CREATED)
    public void uploadDocumentToTrip(@PathVariable("id") Long id, @RequestParam("document") MultipartFile document) throws IOException {
        LOGGER.info("POST /api/v1/documents/trips/{}/ Add file with name {} to trip with id {}", id, document.getOriginalFilename(), id);
        documentsService.saveTripDocument(document, id);
    }

    @PostMapping(path = "/trips/{trip_id}/{location_id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.CREATED)
    public void uploadDocumentToLocation(@PathVariable("trip_id") Long tripId, @PathVariable("location_id") Long locationId,
                                     @RequestParam("document") MultipartFile document) throws IOException {
        LOGGER.info("POST /api/v1/documents/trips/{}/{}/ Add file with name {} to location with id {}", tripId, locationId,
            document.getOriginalFilename(), locationId);
        documentsService.saveLocationDocument(document, tripId, locationId);
    }

    @GetMapping(path = "/trips/{trip_id}")
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.OK)
    public List<String> listTripDocuments(@PathVariable("trip_id") Long tripId) {
        LOGGER.info("GET /api/v1/documents/trips/{} Listing documents for trip {}", tripId, tripId);
        return documentsService.listTripDocuments(tripId);
    }

    @GetMapping(path = "/trips/{trip_id}/{location_id}")
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.OK)
    public List<String> listLocationDocuments(@PathVariable("trip_id") Long tripId, @PathVariable("location_id") Long locationId) {
        LOGGER.info("GET /api/v1/documents/trips/{}/{} Listing documents for trip {} for location {}", tripId, locationId, tripId, locationId);
        return documentsService.listLocationDocuments(tripId, locationId);
    }
}
