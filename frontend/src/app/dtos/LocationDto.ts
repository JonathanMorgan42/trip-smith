import { LocationType } from './LocationType';

export interface LocationDto {
  // TODO: add place name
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
