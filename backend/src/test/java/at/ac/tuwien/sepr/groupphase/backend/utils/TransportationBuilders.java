package at.ac.tuwien.sepr.groupphase.backend.utils;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.googleroutes.GoogleRoutesResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Transportation;

import java.util.List;

public class TransportationBuilders {

    public static GoogleRoutesResponseDto.GoogleRoutesResponseDtoBuilder defaultGoogleRoutesResponse() {
        return GoogleRoutesResponseDto.builder()
            .routes(List.of(defaultRoute().build()));
    }

    public static GoogleRoutesResponseDto.GoogleRoutesResponseDtoBuilder defaultGoogleRoutesResponseDrive() {
        return GoogleRoutesResponseDto.builder()
            .routes(List.of(defaultRoute()
                .fuelConsumption(defaultFuelConsumption().build())
                .build()));
    }

    public static GoogleRoutesResponseDto.GoogleRoutesResponseDtoBuilder defaultGoogleRoutesResponseNonDrive() {
        return GoogleRoutesResponseDto.builder()
            .routes(List.of(defaultRoute()
                .fuelConsumption(null)
                .build()));
    }

    public static GoogleRoutesResponseDto.Route.RouteBuilder defaultRoute() {
        return GoogleRoutesResponseDto.Route.builder()
            .distanceMeters(15000)
            .duration("1800s")
            .polyline(defaultPolyline().build())
            .fuelConsumption(defaultFuelConsumption().build());
    }

    public static GoogleRoutesResponseDto.Polyline.PolylineBuilder defaultPolyline() {
        return GoogleRoutesResponseDto.Polyline.builder()
            .encodedPolyline("encodedPolylineData123");
    }

    public static GoogleRoutesResponseDto.FuelConsumption.FuelConsumptionBuilder defaultFuelConsumption() {
        return GoogleRoutesResponseDto.FuelConsumption.builder()
            .fuelConsumptionMicroliters(2500000L);
    }

    public static Transportation defaultTransportation(){
        return new Transportation();
    }
}