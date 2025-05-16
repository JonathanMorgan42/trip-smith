package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LocationRepository extends JpaRepository<Location, Long> {
    Optional<Location> findByTypeAndCountryAndTripId(LocationType type, String country, Long tripId);

    Optional<Location> findByTypeAndCityAndTripId(LocationType type, String city, Long tripId);

    Optional<Location> findByCountryAndCityAndType(String country, String city, LocationType type);
}
