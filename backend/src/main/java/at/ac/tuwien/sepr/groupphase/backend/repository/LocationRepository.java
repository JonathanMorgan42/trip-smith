package at.ac.tuwien.sepr.groupphase.backend.repository;

import at.ac.tuwien.sepr.groupphase.backend.entity.Location;
import at.ac.tuwien.sepr.groupphase.backend.entity.LocationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface LocationRepository extends JpaRepository<Location, Long> {
    @Query("""
            SELECT l FROM Location l
            WHERE l.type = at.ac.tuwien.sepr.groupphase.backend.entity.LocationType.COUNTRY
              AND l.country = :country
              AND l.trip.id = :tripId
              AND l.startDate <= :startDate
              AND l.endDate >= :endDate
        """)
    List<Location> findCountryWithinDateRange(
        @Param("country") String country,
        @Param("tripId") Long tripId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    @Query("""
            SELECT l FROM Location l
            WHERE l.type = at.ac.tuwien.sepr.groupphase.backend.entity.LocationType.CITY
              AND l.city = :city
              AND l.trip.id = :tripId
              AND l.startDate <= :startDate
              AND l.endDate >= :endDate
        """)
    List<Location> findCityWithinDateRange(
        @Param("city") String city,
        @Param("tripId") Long tripId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    @Query("""
            SELECT l FROM Location l
            WHERE l.type = at.ac.tuwien.sepr.groupphase.backend.entity.LocationType.COUNTRY
              AND l.country = :country
              AND l.trip.id = :tripId
              AND l.startDate <= :endDate
              AND :startDate <= l.endDate
        """)
    List<Location> findOverlappingCountries(
        @Param("country") String country,
        @Param("tripId") Long tripId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    @Query("""
            SELECT l FROM Location l
            WHERE l.type = at.ac.tuwien.sepr.groupphase.backend.entity.LocationType.CITY
              AND l.city = :city
              AND l.trip.id = :tripId
              AND l.startDate <= :endDate
              AND :startDate <= l.endDate
        """)
    List<Location> findOverlappingCities(
        @Param("city") String city,
        @Param("tripId") Long tripId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    List<Location> findByTripIdAndType(Long tripId, LocationType type);

    List<Location> findByTripIdAndTypeAndParentIsNull(Long tripId, LocationType type);
}
