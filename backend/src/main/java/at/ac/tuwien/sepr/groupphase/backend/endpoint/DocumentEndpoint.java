package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.service.DocumentsService;
import lombok.RequiredArgsConstructor;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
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

    @PostMapping(path = "/trips/{trip_id}/transportation/{transportation_id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.CREATED)
    public void uploadDocumentToTransportation(@PathVariable("trip_id") Long tripId, @PathVariable("transportation_id") Long transportationId,
                                         @RequestParam("document") MultipartFile document) throws IOException {
        LOGGER.info("POST /api/v1/documents/trips/{}/{}/ Add file with name {} to transportation with id {}", tripId, transportationId,
            document.getOriginalFilename(), transportationId);
        documentsService.saveTransportationDocument(document, tripId, transportationId);
    }

    @GetMapping("/trips/{trip_id}/{file_name}/download")
    @Secured("ROLE_USER")
    @ResponseBody
    public Resource downloadDocumentFromTrip(@PathVariable("trip_id") Long tripId, @PathVariable("file_name") String filename) throws IOException {
        LOGGER.info("GET /api/v1/documents/trips/{}/{} Download file from trip with id {} with name {}", tripId, filename, tripId, filename);
        return documentsService.getTripDocumentByName(tripId, filename);
    }

    @GetMapping("/trips/{trip_id}/{location_id}/{file_name}/download")
    @Secured("ROLE_USER")
    @ResponseBody
    public Resource downloadDocumentFromLocation(@PathVariable("trip_id") Long tripId, @PathVariable("location_id") Long locationId,
                                                 @PathVariable("file_name") String filename) throws IOException {
        LOGGER.info("GET /api/v1/documents/trips/{}/{}/{} Download file from location with id {} with name {}", tripId, locationId, filename, locationId,
            filename);
        return documentsService.getLocationDocumentByName(tripId, locationId, filename);
    }

    @GetMapping("/trips/{trip_id}/transportation/{transportation_id}/{file_name}/download")
    @Secured("ROLE_USER")
    @ResponseBody
    public Resource downloadDocumentFromTransportation(@PathVariable("trip_id") Long tripId, @PathVariable("transportation_id") Long transportationId,
                                                 @PathVariable("file_name") String filename) throws IOException {
        LOGGER.info("GET /api/v1/documents/trips/{}/{}/{} Download file from transportation with id {} with name {}", tripId, transportationId, filename, transportationId,
            filename);
        return documentsService.getTransportationDocumentByName(tripId, transportationId, filename);
    }

    @DeleteMapping(path = "/trips/{id}/{file_name}")
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDocumentFromTrip(@PathVariable("id") Long id, @PathVariable("file_name") String fileName) throws IOException {
        LOGGER.info("PUT /api/v1/documents/trips/{}/{}/delete Delete file with name {} to trip with id {}", id, fileName, fileName, id);
        documentsService.deleteTripDocumentByName(id, fileName);
    }

    @DeleteMapping(path = "/trips/{trip_id}/{location_id}/{file_name}")
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDocumentFromLocation(@PathVariable("trip_id") Long tripId, @PathVariable("location_id") Long locationId,
                                           @PathVariable("file_name") String fileName) throws IOException {
        LOGGER.info("PUT /api/v1/documents/trips/{}/{}/{}/delete Delete file with name {} from location with id {}", tripId, locationId,
            fileName, fileName, locationId);
        documentsService.deleteLocationDocumentByName(tripId, locationId, fileName);
    }

    @DeleteMapping(path = "/trips/{trip_id}/transportation/{transportation_id}/{file_name}")
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDocumentFromTransportation(@PathVariable("trip_id") Long tripId, @PathVariable("transportation_id") Long transportationId,
                                           @PathVariable("file_name") String fileName) throws IOException {
        LOGGER.info("PUT /api/v1/documents/trips/{}/{}/{}/delete Delete file with name {} from location with id {}", tripId, transportationId,
            fileName, fileName, transportationId);
        documentsService.deleteTransportationDocumentByName(tripId, transportationId, fileName);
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

    @GetMapping(path = "/trips/{trip_id}/transportation/{transportation_id}")
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.OK)
    public List<String> listTransportationDocuments(@PathVariable("trip_id") Long tripId, @PathVariable("transportation_id") Long transportationId) {
        LOGGER.info("GET /api/v1/documents/trips/{}/{} Listing documents for trip {} for transportation {}", tripId, transportationId, tripId, transportationId);
        return documentsService.listTransportationDocuments(tripId, transportationId);
    }
}
