package at.ac.tuwien.sepr.groupphase.backend.utils;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserInfoDto;

public class UserBuilder {
    public static UserInfoDto.UserInfoDtoBuilder defaultUserInfoDtoBuilder() {
        return UserInfoDto.builder().email("a@b.c").id(-100L).name("test");
    }
}
