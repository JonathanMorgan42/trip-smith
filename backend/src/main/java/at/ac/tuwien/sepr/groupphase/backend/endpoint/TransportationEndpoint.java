package at.ac.tuwien.sepr.groupphase.backend.endpoint;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.transportation.TransportationDto;
import at.ac.tuwien.sepr.groupphase.backend.service.TransportationService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import java.lang.invoke.MethodHandles;

@RestController
@RequestMapping(value = "/api/v1/")
@RequiredArgsConstructor
public class TransportationEndpoint {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final TransportationService transportationService;


    @GetMapping("/transportations/{id}")
    @Secured("ROLE_USER")
    public TransportationDto getTransportationById(@PathVariable("id") Long id) {
        LOGGER.info("GET /api/v1/trips/transportations/{}", id);
        return transportationService.getTransportationById(id);
    }
}