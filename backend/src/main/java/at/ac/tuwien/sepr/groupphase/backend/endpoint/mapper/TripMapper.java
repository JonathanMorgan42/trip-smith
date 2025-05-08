package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trips;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between Trip entities and DTOs.
 */
@Component
public class TripMapper {

    /**
     * Convert a trip entity to a trip detail DTO.
     *
     * @param trip the trip entity to convert
     * @return the corresponding trip detail DTO
     */
    public TripDetailDto entityToTripDetailDto(Trips trip) {
        if (trip == null) {
            return null;
        }

        TripDetailDto tripDetailDto = new TripDetailDto();
        tripDetailDto.setId(trip.getId());
        tripDetailDto.setName(trip.getName());
        tripDetailDto.setStartDate(trip.getStartDate());
        tripDetailDto.setEndDate(trip.getEndDate());

        return tripDetailDto;
    }

    /**
     * Convert a trip create DTO to a trip entity.
     *
     * @param tripCreateDto the trip create DTO to convert
     * @return the corresponding trip entity
     */
    public Trips tripCreateDtoToEntity(TripCreateDto tripCreateDto) {
        if (tripCreateDto == null) {
            return null;
        }

        Trips trip = new Trips();
        trip.setName(tripCreateDto.getName());
        trip.setStartDate(tripCreateDto.getStartDate());
        trip.setEndDate(tripCreateDto.getEndDate());

        return trip;
    }
}