package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LocationRepository extends JpaRepository<Location, Long> {
    List<Location> findByTypeAndCountryAndTripId(LocationType type, String country, Long tripId);

    List<Location> findByTypeAndCityAndTripId(LocationType type, String city, Long tripId);

    List<Location> findByCountryAndCityAndFormattedAddressAndTypeAndTripId(String country, String city, String formattedAddress, LocationType type,
                                                                           Long tripId);

    List<Location> findByTripIdAndType(Long tripId, LocationType type);

    List<Location> findByTripIdAndTypeAndParentIsNull(Long tripId, LocationType type);
}
