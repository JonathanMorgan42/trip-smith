import { LocationType } from './LocationType';

export interface LocationDto {
  id?: number;
  tripId: number;
  latitude: number;
  longitude: number;
  country?: string;
  city?: string;
  postalCode?: string;
  formattedAddress?: string;
  startDate?: string;
  endDate?: string;
  type?: LocationType;
}
