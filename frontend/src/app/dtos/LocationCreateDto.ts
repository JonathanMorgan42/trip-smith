import { LocationType } from './LocationType';

export interface LocationCreateDto {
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
