package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.GoogleRoutes.GoogleRoutesResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.GasType;
import at.ac.tuwien.sepr.groupphase.backend.entity.TransportationMode;

import java.math.BigDecimal;

/**
 * Service interface for interacting with Google Routes API.
 * Provides methods to retrieve route information, extract route details,
 * and calculate cost estimates based on fuel consumption.
*/
public interface GoogleRoutesService {

    /**
     * Retrieves route information from the Google Routes API based on the specified parameters.
     * This method queries the Google Routes API to get the optimal route between two addresses
     * considering transportation mode, route preferences, and fuel type.
     *
     * Note: Input validation is performed at the controller layer via Bean Validation annotations.
     * This method assumes all required parameters have been validated and are not null.
     *
     * @param startAddress the starting address for the route (validated as non-null at controller layer)
     * @param endAddress the destination address for the route (validated as non-null at controller layer)
     * @param transportationMode the mode of transportation (e.g., DRIVING, WALKING, TRANSIT, BICYCLE)
     * @param avoidTolls whether to avoid toll roads in the route calculation
     * @param avoidHighways whether to avoid highways in the route calculation
     * @param avoidFerries whether to avoid ferry crossings in the route calculation
     * @param gasType the type of fuel/gas used by the vehicle for consumption calculations
     * @return GoogleRoutesResponseDto containing the complete route information from Google Routes API
     */
    GoogleRoutesResponseDto getRoute(String startAddress, String endAddress,
                                     TransportationMode transportationMode,
                                     Boolean avoidTolls, Boolean avoidHighways, Boolean avoidFerries,
                                     GasType gasType);

    /**
     * Extracts the total duration of the route in seconds from the Google Routes API response.
     *
     * @param response the Google Routes API response containing route information (validated as non-null)
     * @return the total duration of the route in seconds, or null if duration information is not available
     */
    Integer getDurationSeconds(GoogleRoutesResponseDto response);

    /**
     * Extracts the total distance of the route in meters from the Google Routes API response.
     *
     * @param response the Google Routes API response containing route information
     * @return the total distance of the route in meters, or null if distance information is not available
     */
    Integer getDistanceMeters(GoogleRoutesResponseDto response);

    /**
     * Extracts the encoded polyline representation of the route from the Google Routes API response.
     * The encoded polyline is a compressed representation of the route geometry that can be
     * used for displaying the route on a map.
     *
     * @param response the Google Routes API response containing route information (validated as non-null)
     * @return the encoded polyline string representing the route geometry
     */
    String getEncodedPolyline(GoogleRoutesResponseDto response);

    /**
     * Extracts the estimated fuel consumption in microliters from the Google Routes API response.
     * The fuel consumption is calculated based on the vehicle type, route characteristics,
     * and traffic conditions.
     *
     * @param response the Google Routes API response containing route information
     * @return the estimated fuel consumption in microliters,
     */
    Long getFuelConsumptionMicroliters(GoogleRoutesResponseDto response);

    /**
     * Calculates the estimated cost of the trip based on fuel consumption and current fuel price.
     *
     * @param response the Google Routes API response containing fuel consumption information (validated as non-null)
     * @param fuelPricePerLiter the current price of fuel per liter
     * @return the estimated cost of the trip as a BigDecimal with appropriate precision,
     */
    BigDecimal calculateEstimatedCost(GoogleRoutesResponseDto response, BigDecimal fuelPricePerLiter);
}