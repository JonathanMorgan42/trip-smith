import { LocationType } from '../shared/models/location-type.enum';

export interface LocationDto {
  id: number;
  tripId: number;
  latitude: number;
  longitude: number;
  country?: string | null;
  city?: string | null;
  postalCode?: string | null;
  formattedAddress?: string | null;
  locationName?: string | null;
  startDate?: string | null;
  endDate?: string | null;
  type: LocationType;
  children?: LocationDto[];

}
