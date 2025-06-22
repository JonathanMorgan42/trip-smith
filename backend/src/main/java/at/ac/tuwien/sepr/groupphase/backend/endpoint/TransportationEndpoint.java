package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.service.TransportationService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;

@RestController
@RequestMapping(value = "/api/v1/transportations")
@RequiredArgsConstructor
@Secured("ROLE_USER")
public class TransportationEndpoint {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TransportationService transportationService;


    @GetMapping("/{id}")
    @Secured("ROLE_USER")
    public TransportationDto getTransportationById(@PathVariable("id") Long id) {
        LOGGER.info("GET /api/v1/transportations/{}", id);
        return transportationService.getTransportationDtoById(id);
    }

    @PutMapping("/{id}")
    @Secured("ROLE_USER")
    public TransportationDto updateTransportation(@PathVariable("id") Long id, @RequestBody TransportationUpdateDto updateTransportation) {
        LOGGER.info("GET /api/v1/{} updating transportation with id {}", id, id);
        return transportationService.updateTransportation(id, updateTransportation);
    }


    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Secured("ROLE_USER")
    public void deleteTransportation(@PathVariable("id") Long id) {
        LOGGER.info("DELETE /api/v1/transportations/{} deleting the transportation with id {}", id, id);
        transportationService.deleteTransportation(id);
    }

    @GetMapping("/{id}/note")
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.OK)
    public NoteDto getNoteOfLocation(@PathVariable("id") Long id) {
        LOGGER.info("GET /api/v1/locations/{}/note Getting note of location with id {}", id, id);
        return transportationService.getNoteOfTransportation(id);
    }

    @PutMapping("/{id}/note")
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.OK)
    public NoteDto setNoteForLocation(@PathVariable("id") Long id, @RequestBody NoteDto setNoteDto) {
        LOGGER.info("POST /api/v1/locations/{}/note Set note for location {} with following content: {}", id, id, setNoteDto);
        return transportationService.setNoteOfTransportation(id, setNoteDto);
    }
}