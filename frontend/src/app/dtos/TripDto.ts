import { UserInfoDto } from './UserInfoDto';

export interface TripDto {
  id: number;
  name: string;
  startDate: Date;
  endDate: Date;
  owner: UserInfoDto;
  isOwner: boolean;
}
