package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.user.UserInfoDto;

public record NoteLockDto(
    Long noteId,
    UserInfoDto lockedBy
){}
