package at.ac.tuwien.sepr.groupphase.backend.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripUpdateRestDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trips;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface TripMapper {

    @Mapping(target = "id", ignore = true)
    Trips tripCreateDtoToEntity(TripCreateDto tripCreateDto);

    @Mapping(target = "ownerName", expression = "java(trip.getOwner() != null ? trip.getOwner().getName() : \"\")")
    TripDetailDto entityToTripDetailDto(Trips trip);

    @Mapping(target = "id", source = "id")
    TripUpdateDto tripUpdateRestDtoToTripUpdateDto(TripUpdateRestDto tripUpdateRestDto, Long id);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void tripUpdateDtoToUpdatedTrip(TripUpdateDto updateDto, @MappingTarget Trips trip);
}