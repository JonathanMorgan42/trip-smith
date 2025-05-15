package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.LocationDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.mapper.LocationMapper;
import at.ac.tuwien.sepr.groupphase.backend.mapper.TripMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.LocationRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.LocationService;
import at.ac.tuwien.sepr.groupphase.backend.service.TripService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.lang.invoke.MethodHandles;

@Service
@Validated
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final LocationRepository locationRepository;
    private final LocationMapper locationMapper;
    private final TripMapper tripMapper;
    private final TripService tripService;

    @Override
    public LocationDetailDto createLocation(@Valid LocationCreateDto createDto) {
        LOGGER.trace("Creating location {}", createDto);
        System.out.println("test");
        Location locationToCreate = locationMapper.locationCreateDtoToEntity(createDto);
        locationToCreate.setTrip(tripMapper.tripDetailDtoToEntity(tripService.getTripById(createDto.tripId())));
        // TODO more logic. To be more specific logic around the grouping thing.
        System.out.println(createDto);
        System.out.println(locationToCreate);

        return locationMapper.entityToLocationDetailDto(locationRepository.save(locationToCreate));
    }
}
