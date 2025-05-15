package at.ac.tuwien.sepr.groupphase.backend.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.TripUpdateRestDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TripMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "owner", ignore = true)
    Trip tripCreateDtoToEntity(TripCreateDto tripCreateDto);

    @Mapping(target = "id", source = "id")
    Trip tripDetailDtoToEntity(TripDetailDto tripDetailDto);

    @Mapping(target = "ownerName", source = "owner.name")
    TripDetailDto entityToTripDetailDto(Trip trip);

    @Mapping(target = "id", source = "id")
    TripUpdateDto tripUpdateRestDtoToTripUpdateDto(TripUpdateRestDto tripUpdateRestDto, Long id);

    Trip tripUpdateDtoToTrip(TripUpdateDto updateDto);
}