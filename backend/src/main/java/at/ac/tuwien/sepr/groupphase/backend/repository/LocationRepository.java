package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LocationRepository extends JpaRepository<Location, Long> {
    Optional<Location> findByTypeAndCountryAndTripId(LocationType type, String country, Long tripId);

    Optional<Location> findByTypeAndCityAndTripId(LocationType type, String city, Long tripId);

    Optional<Location> findByCountryAndCityAndType(String country, String city, LocationType type);

    Optional<Location> findByCountryAndCityAndTypeAndTripIdAndStartDateAndEndDate(String country, String city, LocationType type, Long tripId,
                                                                                  LocalDate startDate,
                                                                                  LocalDate endDate);

    List<Location> findByTripIdAndType(Long tripId, LocationType type);

    List<Location> findByTripIdAndTypeAndParentIsNull(Long tripId, LocationType type);
}
