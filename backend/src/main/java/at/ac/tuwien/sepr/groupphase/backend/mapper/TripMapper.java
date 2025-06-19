package at.ac.tuwien.sepr.groupphase.backend.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note.NoteDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripInviteTokenDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.trip.TripUpdateRestDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Trip;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface TripMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "owner", ignore = true)
    Trip tripCreateDtoToEntity(TripCreateDto tripCreateDto);

    @Mapping(target = "owner", source = "trip.owner")
    TripDetailDto entityToTripDetailDto(Trip trip, Boolean isOwner);

    @Mapping(target = "id", source = "id")
    TripUpdateDto tripUpdateRestDtoToTripUpdateDto(TripUpdateRestDto tripUpdateRestDto, Long id);

    Trip tripUpdateDtoToTrip(TripUpdateDto updateDto, @MappingTarget Trip trip);

    void updateTripWithNote(NoteDto noteCreateDto, @MappingTarget Trip trip);

    @Mapping(source = "note.id", target = "id")
    @Mapping(source = "note.content", target = "content")
    NoteDto toNoteDtoFromTrip(Trip trip);

    @Mapping(target = "token", source = "token")
    @Mapping(target = "validUntil", source = "tokenExpiration")
    TripInviteTokenDto toInviteTokenDtoFromTrip(Trip trip);
}