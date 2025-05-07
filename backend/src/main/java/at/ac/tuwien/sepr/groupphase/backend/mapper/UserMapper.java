package at.ac.tuwien.sepr.groupphase.backend.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegisterDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.repository.dto.ApplicationUserRegisterDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "password", source = "hashedPassword")
    ApplicationUserRegisterDto toApplicationUserRegisterDto(UserRegisterDto userRegisterDto, String hashedPassword);

    @Mapping(target = "id", ignore = true)
    ApplicationUser toEntity(ApplicationUserRegisterDto applicationUserRegisterDto);
}
