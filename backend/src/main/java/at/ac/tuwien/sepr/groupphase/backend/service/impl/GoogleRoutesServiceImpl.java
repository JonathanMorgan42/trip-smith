package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.GoogleRoutes.GoogleRoutesResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.GoogleRoutes.GoogleRoutesRequestDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.TransportationMode;
import at.ac.tuwien.sepr.groupphase.backend.entity.GasType;
import at.ac.tuwien.sepr.groupphase.backend.mapper.GoogleRoutesMapper;
import at.ac.tuwien.sepr.groupphase.backend.service.GoogleRoutesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.lang.invoke.MethodHandles;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class GoogleRoutesServiceImpl implements GoogleRoutesService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private static final String GOOGLE_ROUTES_URL = "https://routes.googleapis.com/directions/v2:computeRoutes";

    @Value("${google.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate;
    private final GoogleRoutesMapper googleRoutesMapper;

    public GoogleRoutesServiceImpl(RestTemplate restTemplate, GoogleRoutesMapper googleRoutesMapper) {
        this.restTemplate = restTemplate;
        this.googleRoutesMapper = googleRoutesMapper;
    }

    @Override
    public GoogleRoutesResponseDto getRoute(String startAddress, String endAddress,
                                            TransportationMode transportationMode,
                                            Boolean avoidTolls, Boolean avoidHighways, Boolean avoidFerries,
                                            GasType gasType) {

        LOGGER.trace("Getting route from {} to {} with mode {} and gas type {}", startAddress, endAddress, transportationMode, gasType);

        try {
            GoogleRoutesRequestDto request = createRequest(startAddress, endAddress, transportationMode, avoidTolls, avoidHighways,
                avoidFerries, gasType);
            HttpHeaders headers = createHeaders();
            HttpEntity<GoogleRoutesRequestDto> entity = new HttpEntity<>(request, headers);

            ResponseEntity<GoogleRoutesResponseDto> response = restTemplate.exchange(
                GOOGLE_ROUTES_URL, HttpMethod.POST, entity, GoogleRoutesResponseDto.class);

            LOGGER.debug("Successfully got route response");
            return response.getBody();

        } catch (Exception e) {
            LOGGER.error("Failed to get route from Google API: {}", e.getMessage());
            throw new RuntimeException("Failed to get route information", e);
        }
    }

    private GoogleRoutesRequestDto createRequest(String startAddress, String endAddress, TransportationMode transportationMode,
                                                 Boolean avoidTolls, Boolean avoidHighways, Boolean avoidFerries,
                                                 GasType gasType) {

        // Route modifiers and vehicle info are only supported for DRIVE mode
        if (transportationMode == TransportationMode.DRIVE) {
            return createDriveRequest(startAddress, endAddress, avoidTolls, avoidHighways, avoidFerries, gasType);
        } else {
            return createNonDriveRequest(startAddress, endAddress, transportationMode);
        }
    }

    private GoogleRoutesRequestDto createDriveRequest(String startAddress, String endAddress,
                                                      Boolean avoidTolls, Boolean avoidHighways, Boolean avoidFerries,
                                                      GasType gasType) {

        GoogleRoutesRequestDto.VehicleInfo vehicleInfo = null;
        if (gasType != null) {
            vehicleInfo = new GoogleRoutesRequestDto.VehicleInfo(googleRoutesMapper.mapGasTypeToEmissionType(gasType));
        }

        GoogleRoutesRequestDto.RouteModifiers routeModifiers = new GoogleRoutesRequestDto.RouteModifiers(
            avoidTolls != null ? avoidTolls : false,
            avoidHighways != null ? avoidHighways : false,
            avoidFerries != null ? avoidFerries : false,
            vehicleInfo
        );

        // Add fuel consumption to extra computations if gas type is provided
        List<String> extraComputations = gasType != null ? List.of("FUEL_CONSUMPTION") : null;

        return new GoogleRoutesRequestDto(
            new GoogleRoutesRequestDto.Origin(startAddress),
            new GoogleRoutesRequestDto.Destination(endAddress),
            "DRIVE",
            gasType != null ? "TRAFFIC_AWARE_OPTIMAL" : "TRAFFIC_AWARE",
            false,
            routeModifiers,
            "en-US",
            "IMPERIAL",
            extraComputations
        );
    }

    private GoogleRoutesRequestDto createNonDriveRequest(String startAddress, String endAddress,
                                                         TransportationMode transportationMode) {
        LOGGER.debug("Creating {} request without route modifiers", transportationMode);

        return new GoogleRoutesRequestDto(
            new GoogleRoutesRequestDto.Origin(startAddress),
            new GoogleRoutesRequestDto.Destination(endAddress),
            googleRoutesMapper.mapTransportationMode(transportationMode),
            null,
            false,
            null,
            "en-US",
            "IMPERIAL",
            null
        );
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/json");
        headers.set("X-Goog-Api-Key", apiKey);
        headers.set("X-Goog-FieldMask",
            "routes.duration,routes.distanceMeters,routes.polyline.encodedPolyline,routes.travelAdvisory.fuelConsumptionMicroliters");
        return headers;
    }

    private Integer parseDurationToSeconds(String duration) {
        if (duration == null || duration.isEmpty()) {
            return null;
        }
        return Integer.parseInt(duration.replace("s", ""));
    }

    @Override
    public Integer getDurationSeconds(GoogleRoutesResponseDto response) {
        if (response != null && response.routes() != null && !response.routes().isEmpty()) {
            String duration = response.routes().getFirst().duration();
            return parseDurationToSeconds(duration);
        }
        return null;
    }

    @Override
    public Integer getDistanceMeters(GoogleRoutesResponseDto response) {
        if (response != null && response.routes() != null && !response.routes().isEmpty()) {
            return response.routes().getFirst().distanceMeters();
        }
        return null;
    }

    @Override
    public String getEncodedPolyline(GoogleRoutesResponseDto response) {
        if (response != null && response.routes() != null && !response.routes().isEmpty()
            && response.routes().getFirst().polyline() != null) {
            return response.routes().getFirst().polyline().encodedPolyline();
        }
        return null;
    }

    @Override
    public Long getFuelConsumptionMicroliters(GoogleRoutesResponseDto response) {
        if (response != null && response.routes() != null && !response.routes().isEmpty()) {
            GoogleRoutesResponseDto.Route route = response.routes().getFirst();
            if (route.travelAdvisory() != null) {
                return route.travelAdvisory().fuelConsumptionMicroliters();
            }
        }
        return null;
    }

    @Override
    public BigDecimal calculateEstimatedCost(GoogleRoutesResponseDto response, BigDecimal fuelPricePerLiter) {
        if (fuelPricePerLiter == null || fuelPricePerLiter.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        Long fuelConsumptionMicroliters = getFuelConsumptionMicroliters(response);
        if (fuelConsumptionMicroliters == null || fuelConsumptionMicroliters <= 0) {
            return null;
        }

        // Convert microliters to liters
        BigDecimal fuelConsumptionLiters = BigDecimal.valueOf(fuelConsumptionMicroliters)
            .divide(BigDecimal.valueOf(1_000_000), 6, RoundingMode.HALF_UP);

        BigDecimal estimatedCost = fuelConsumptionLiters.multiply(fuelPricePerLiter);

        return estimatedCost.setScale(2, RoundingMode.HALF_UP);
    }
}