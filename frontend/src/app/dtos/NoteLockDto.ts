import { UserInfoDto } from './UserInfoDto';

export interface NoteLockDto {
  id: number;
  lockedBy: UserInfoDto;
}
