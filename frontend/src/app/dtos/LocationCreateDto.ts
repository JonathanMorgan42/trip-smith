import { LocationType } from './LocationType';

export interface LocationCreateDto {
  latitude: number;
  longitude: number;
  country?: string;
  city?: string;
  postalCode?: string;
  formattedAddress?: string;
  locationName?: string;
  startDate: Date;
  endDate: Date;
  type?: LocationType;
}
