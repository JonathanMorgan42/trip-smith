import { TransportationMode } from './TransportationMode';
import { GasType } from './GasType';

export interface TransportationCreateDto {
  transportationMode: TransportationMode;
  startAddress: string;
  endAddress: string;
  cityId: number;
  estimatedCost?: number;
  fuelPrice?: number;
  gasType?: GasType;
  departureTime?: Date;
  arrivalTime?: Date;
  avoidTolls?: boolean;
  avoidHighways?: boolean;
  avoidFerries?: boolean;
}
