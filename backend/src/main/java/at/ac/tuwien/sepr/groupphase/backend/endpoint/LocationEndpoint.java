package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.service.LocationService;
import lombok.RequiredArgsConstructor;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;

@RestController
@RequestMapping("/api/v1/locations")
@RequiredArgsConstructor
public class LocationEndpoint {
    private static final org.slf4j.Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final LocationService locationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Secured("ROLE_USER")
    public LocationDto createLocation(@RequestBody LocationCreateDto locationCreateDto) {
        LOGGER.info("POST /api/v1/locations/ Creating location with {}", locationCreateDto);
        return locationService.createLocation(locationCreateDto);
    }

    @GetMapping("/{id}/note")
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.OK)
    public NoteDto getNoteOfLocation(@PathVariable("id") Long id) {
        LOGGER.info("GET /api/v1/locations/{}/note Getting note of location with id {}", id, id);
        return locationService.getNoteOfLocation(id);
    }

    @PutMapping("/{id}/note")
    @Secured("ROLE_USER")
    @ResponseStatus(HttpStatus.OK)
    public NoteDto setNoteForLocation(@PathVariable("id") Long id, @RequestBody NoteDto setNoteDto) {
        LOGGER.info("POST /api/v1/locations/{id}/note Set note for location {} with following content: {}", id, setNoteDto);
        return locationService.setNoteOfLocation(id, setNoteDto);
    }
}
