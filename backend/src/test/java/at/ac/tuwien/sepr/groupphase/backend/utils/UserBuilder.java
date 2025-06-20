package at.ac.tuwien.sepr.groupphase.backend.utils;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserInfoDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;

public class UserBuilder {
    public static UserInfoDto.UserInfoDtoBuilder defaultUserInfoDtoBuilder() {
        return UserInfoDto.builder().email("a@b.c").id(-100L).name("test");
    }

    public static User defaultUserWithId() {
        return new User(1L, "test", "test@test.test", "abc");
    }

    public static User defaultUser() {
        return new User("test", "test@test.test", "abc");
    }
}
