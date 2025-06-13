package at.ac.tuwien.sepr.groupphase.backend.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserRegisterDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passwordHash", source = "hashedPassword")
    @Mapping(target = "authProvider", constant = "LOCAL")
    User toEntity(UserRegisterDto userRegisterDto, String hashedPassword);

    UserInfoDto entityToUserInfoDto(User user);
}
