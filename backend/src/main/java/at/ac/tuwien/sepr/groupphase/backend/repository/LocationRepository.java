package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LocationRepository extends JpaRepository<Location, Long> {
    List<Location> findByTypeAndCountryAndTripId(LocationType type, String country, Long tripId);

    List<Location> findByTypeAndCityAndTripId(LocationType type, String city, Long tripId);

    @Query("SELECT l FROM Location l WHERE l.country = :country AND l.city = :city AND l.formattedAddress = :formattedAddress AND l.type = :type AND l.trip.id = :tripId")
    List<Location> findByPossibleDuplicateValues(@Param("country") String country,
                                                 @Param("city") String city,
                                                 @Param("formattedAddress") String formattedAddress,
                                                 @Param("type") LocationType type,
                                                 @Param("tripId") Long tripId);

    List<Location> findByTripIdAndType(Long tripId, LocationType type);

    List<Location> findByTripIdAndTypeAndParentIsNull(Long tripId, LocationType type);

    Optional<Location> findById(Long id);
}
