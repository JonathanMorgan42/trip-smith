import { TransportationMode } from './TransportationMode';
import { GasType } from './GasType';

export interface TransportationUpdateDto {
  cityId: number;
  transportationMode: TransportationMode;

  startAddress: string;
  endAddress: string;

  estimatedCost?: number;
  fuelPrice?: number;
  gasType?: GasType;

  departureTime?: string;
  arrivalTime?: string;

  avoidTolls?: boolean;
  avoidHighways?: boolean;
  avoidFerries?: boolean;
}
