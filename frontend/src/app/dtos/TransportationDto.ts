import { TransportationMode } from './TransportationMode';
import { GasType } from './GasType';


export interface TransportationDto {
  id: number;
  name: number;
  transportationMode: TransportationMode;
  encodedPolyline: string;
  distanceMeters: number;
  durationSeconds: number;
  startAddress: string;
  endAddress: string;
  estimatedCost?: number;
  fuelPrice?: number;
  gasType?: GasType;
  departureTime?: Date;
  arrivalTime?: Date;
  avoidTolls?: boolean;
  avoidHighways?: boolean;
  avoidFerries?: boolean;
}
