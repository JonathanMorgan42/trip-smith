package at.ac.tuwien.sepr.groupphase.backend.integrationtest;

import at.ac.tuwien.sepr.groupphase.backend.entity.Trips;
import at.ac.tuwien.sepr.groupphase.backend.repository.TripRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@ActiveProfiles({"test", "generateData"})
public class TripRepositoryTest {

    @Autowired
    private TripRepository tripRepository;

    @Test
    public void givenValidTrip_whenSave_thenTripIsPersisted() {
        Trips trip = new Trips();
        trip.setName("Test Trip");
        trip.setStartDate(LocalDate.now().plusDays(1));
        trip.setEndDate(LocalDate.now().plusDays(2));

        Trips savedTrip = tripRepository.save(trip);

        assertNotNull(savedTrip.getId());
        Optional<Trips> foundTrip = tripRepository.findById(savedTrip.getId());
        assertTrue(foundTrip.isPresent());
        assertEquals("Test Trip", foundTrip.get().getName());
    }

    @Test
    public void givenExistingTripId_whenFindById_thenReturnTrip() {
        Trips trip = new Trips();
        trip.setName("Test Trip");
        trip.setStartDate(LocalDate.now().plusDays(1));
        trip.setEndDate(LocalDate.now().plusDays(2));
        Trips savedTrip = tripRepository.save(trip);

        Optional<Trips> foundTrip = tripRepository.findById(savedTrip.getId());

        assertTrue(foundTrip.isPresent());
        assertEquals(savedTrip.getId(), foundTrip.get().getId());
    }
}